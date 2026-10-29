package com.tysiac.service.match;

import com.tysiac.agent.AgentDecision;
import com.tysiac.engine.Card;
import com.tysiac.engine.GamePhase;
import com.tysiac.engine.GameRuleException;
import com.tysiac.engine.Rules;
import com.tysiac.engine.ThousandMatch;
import com.tysiac.engine.ThousandRound;
import com.tysiac.exception.NotFoundException;
import com.tysiac.model.game.GameSession;
import com.tysiac.model.game.GameStateMapper;
import com.tysiac.model.game.dto.GameStateDto;
import com.tysiac.model.match.GameMatch;
import com.tysiac.model.match.MatchStatus;
import com.tysiac.model.match.Seat;
import com.tysiac.model.match.dto.CreateMatchRequest;
import com.tysiac.model.move.MoveRecord;
import com.tysiac.model.move.MoveType;
import com.tysiac.model.player.Player;
import com.tysiac.model.round.GameRound;
import com.tysiac.model.round.RoundMapper;
import com.tysiac.model.round.dto.RoundSummaryDto;
import com.tysiac.repository.match.GameMatchRepository;
import com.tysiac.repository.move.GameMoveRepository;
import com.tysiac.repository.round.GameRoundRepository;
import com.tysiac.service.agent.AgentFactory;
import com.tysiac.service.agent.AgentSelection;
import com.tysiac.service.player.PlayerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;

// Przebieg partii człowiek vs agent. Każda akcja człowieka jest walidowana przez silnik gry, potem agent
// wykonuje swoje ruchy, aż znów przyjdzie kolej człowieka.
@Service
@RequiredArgsConstructor
public class MatchService {

    private static final int HUMAN = Seat.HUMAN.index();
    private static final int AGENT = Seat.AGENT.index();

    private final PlayerService playerService;
    private final AgentFactory agentFactory;
    private final GameSessionRegistry registry;
    private final GameMatchRepository matchRepository;
    private final GameRoundRepository roundRepository;
    private final GameMoveRepository moveRepository;
    private final GameStateMapper stateMapper;
    private final RoundMapper roundMapper;
    private final GameStatePublisher publisher;

    // Partia

    // Nowa partia: tworzy przeciwnika (AgentFactory), zapisuje partię w bazie, trzyma silnik gry w pamięci
    // (GameSessionRegistry) i rozdaje pierwsze rozdanie.
    @Transactional
    public GameStateDto startMatch(CreateMatchRequest request) {
        Player player = playerService.getEntity(request.playerId());
        Random random = new SecureRandom();
        AgentSelection selection = agentFactory.create();

        GameMatch entity = new GameMatch();
        entity.setPlayer(player);
        entity.setAgentName(selection.displayName());
        entity.setAiModel(selection.model());
        entity = matchRepository.save(entity);

        // silnik gry (karty, zasady) żyje w pamięci; do bazy trafiają rozliczone rozdania
        GameSession session = new GameSession(entity.getId(), player.getId(), player.getNickname(), selection.agent(),
                new ThousandMatch(random));
        registry.register(session);
        startRound(session);
        return publish(session);
    }

    public GameStateDto getState(Long matchId) {
        GameSession session = registry.get(matchId);
        synchronized (session) {
            return stateMapper.toDto(session);
        }
    }

    // Nowe rozdanie po rozliczeniu poprzedniego (gdy partia trwa).
    @Transactional
    public GameStateDto nextRound(Long matchId) {
        return act(matchId, session -> {
            if (!session.round().isDone()) {
                throw new GameRuleException("Rozdanie jeszcze trwa");
            }
            if (session.getStatus() != MatchStatus.IN_PROGRESS) {
                throw new GameRuleException("Partia jest zakończona");
            }
            startRound(session);
        });
    }

    // Przerywa partię: status ABANDONED w bazie i usunięcie z pamięci.
    @Transactional
    public GameStateDto abandon(Long matchId) {
        GameSession session = registry.get(matchId);
        synchronized (session) {
            if (session.getStatus() == MatchStatus.IN_PROGRESS) {
                session.setStatus(MatchStatus.ABANDONED);
                GameMatch entity = getMatch(matchId);
                entity.setStatus(MatchStatus.ABANDONED);
                entity.setFinishedAt(LocalDateTime.now());
            }
            GameStateDto state = publish(session);
            registry.remove(matchId);
            return state;
        }
    }

    // Rozliczone rozdania partii z bazy.
    @Transactional(readOnly = true)
    public List<RoundSummaryDto> findRounds(Long matchId) {
        getMatch(matchId);
        return roundRepository.findByMatchIdOrderByRoundNumberAsc(matchId).stream().map(roundMapper::toDto).toList();
    }

    // Ruchy człowieka

    // Odzywka człowieka (kwota albo 0 = pas), potem ruchy agenta.
    @Transactional
    public GameStateDto bid(Long matchId, int amount) {
        return act(matchId, session -> {
            requireHumanTurn(session, GamePhase.BIDDING);
            session.round().bid(HUMAN, amount);
            record(session, Seat.HUMAN, MoveType.BID, amount, List.of());
        });
    }

    // Człowiek bierze musik (w ciemno), potem gra dalej.
    @Transactional
    public GameStateDto chooseMusik(Long matchId, int index) {
        return act(matchId, session -> {
            requireHumanTurn(session, GamePhase.MUSIK_CHOICE);
            session.round().chooseMusik(HUMAN, index);
            record(session, Seat.HUMAN, MoveType.MUSIK, index, List.of());
        });
    }

    // Człowiek odkłada 2 karty.
    @Transactional
    public GameStateDto discard(Long matchId, List<Integer> cardIds) {
        return act(matchId, session -> {
            requireHumanTurn(session, GamePhase.DISCARDING);
            List<Card> cards = cardIds.stream().map(Card::fromId).toList();
            session.round().discard(HUMAN, cards);
            record(session, Seat.HUMAN, MoveType.DISCARD, null, cards);
        });
    }

    // Człowiek deklaruje, ile zagra; potem pierwsza lewa.
    @Transactional
    public GameStateDto declare(Long matchId, int amount) {
        return act(matchId, session -> {
            requireHumanTurn(session, GamePhase.DECLARING);
            session.round().declare(HUMAN, amount);
            record(session, Seat.HUMAN, MoveType.DECLARE, amount, List.of());
        });
    }

    // Człowiek zagrywa kartę; silnik sprawdza legalność, potem odpowiada agent.
    @Transactional
    public GameStateDto playCard(Long matchId, int cardId) {
        return act(matchId, session -> {
            requireHumanTurn(session, GamePhase.PLAYING);
            Card card = Card.fromId(cardId);
            if (!session.round().getHand(HUMAN).contains(card)) {
                throw new GameRuleException("Nie masz karty " + card);
            }
            session.round().playCard(HUMAN, card);
            record(session, Seat.HUMAN, MoveType.PLAY, null, List.of(card));
        });
    }

    // Wspólny przebieg akcji

    // Wspólny schemat każdej akcji człowieka:
    //   1. pobranie partii z pamięci,
    //   2. ruch człowieka - silnik gry sprawdza zasady i w razie błędu rzuca GameRuleException (400),
    //   3. ruchy agenta, aż znów przyjdzie kolej człowieka,
    //   4. nowy stan wysłany przez WebSocket i zwrócony w odpowiedzi REST. synchronized: dwa szybkie kliknięcia
    //      nie wykonają się równolegle na tej samej partii.
    private GameStateDto act(Long matchId, Consumer<GameSession> humanAction) {
        GameSession session = registry.get(matchId);
        synchronized (session) {
            if (session.getStatus() != MatchStatus.IN_PROGRESS) {
                throw new GameRuleException("Partia jest zakończona");
            }
            humanAction.accept(session);
            playAgentTurns(session);
            return publish(session);
        }
    }

    // Rozdaje nowe karty i - jeśli pierwszy ruch należy do agenta (licytacja) - od razu go wykonuje.
    private void startRound(GameSession session) {
        session.getMatch().startRound();
        session.getRoundMoves().clear();
        playAgentTurns(session);
    }

    // Agent gra, dopóki ma ruch (np. odpowiada do lewy, a po wzięciu lewy wychodzi do następnej).
    private void playAgentTurns(GameSession session) {
        ThousandRound round = session.round();
        // agent decyduje na podstawie stanu silnika; silnik sam zmienia kolejkę i fazę
        while (!round.isDone() && round.getCurrentPlayer() == AGENT) {
            recordAgentDecision(session, session.getAgent().act(round, AGENT));
        }
        // po 10. lewie (albo gdy ostatnią kartę zagrał człowiek) - rozliczenie
        if (round.isDone()) {
            finishRound(session);
        }
    }

    // Zapamiętuje ruch agenta, żeby po rozdaniu zapisać pełną historię ruchów w bazie.
    private void recordAgentDecision(GameSession session, AgentDecision decision) {
        switch (decision.phase()) {
            case BIDDING -> record(session, Seat.AGENT, MoveType.BID, decision.amount(), List.of());
            case MUSIK_CHOICE -> record(session, Seat.AGENT, MoveType.MUSIK, decision.musikIndex(), List.of());
            case DISCARDING -> record(session, Seat.AGENT, MoveType.DISCARD, null, decision.cards());
            case DECLARING -> record(session, Seat.AGENT, MoveType.DECLARE, decision.amount(), List.of());
            case PLAYING -> record(session, Seat.AGENT, MoveType.PLAY, null, decision.cards());
            case FINISHED -> {
                // agent nie podejmuje decyzji po zakończeniu rozdania
            }
        }
    }

    // Rozliczenie rozdania: wynik partii w silniku, zapis rozdania i ruchów w bazie.
    private void finishRound(GameSession session) {
        ThousandMatch match = session.getMatch();
        // silnik liczy punkty: kontrakt rozgrywającego (+/-), punkty obrońcy, beczka, koniec partii
        ThousandMatch.RoundSummary summary = match.settleRound();
        GameMatch entity = getMatch(session.getMatchId());

        // zapis rozdania i wszystkich jego ruchów (tabele game_round i game_move)
        GameRound round = roundRepository.save(roundMapper.toEntity(summary, entity));
        List<MoveRecord> moves = session.getRoundMoves();
        for (int i = 0; i < moves.size(); i++) {
            var move = moves.get(i).toEntity(i + 1);
            move.setRound(round);
            moveRepository.save(move);
        }
        moves.clear();

        entity.setHumanScore(match.getScore(HUMAN));
        entity.setAgentScore(match.getScore(AGENT));
        entity.setRoundsPlayed(match.getHistory().size());

        // ktoś przekroczył 1000 - koniec partii
        if (match.isOver()) {
            Integer winner = match.winner();
            session.setStatus(MatchStatus.FINISHED);
            entity.setStatus(MatchStatus.FINISHED);
            entity.setWinner(winner == null ? null : Seat.of(winner));
            entity.setFinishedAt(LocalDateTime.now());
        }
    }

    // Dopisuje ruch do historii bieżącego rozdania (zapisywanej w bazie po rozliczeniu).
    private void record(GameSession session, Seat seat, MoveType type, Integer amount, List<Card> cards) {
        session.getRoundMoves().add(new MoveRecord(seat, type, amount, cards));
    }

    // Sprawdza, czy to właściwa faza i kolej człowieka - inaczej 400 z komunikatem.
    private static void requireHumanTurn(GameSession session, GamePhase phase) {
        ThousandRound round = session.round();
        if (round.getPhase() != phase) {
            throw new GameRuleException("Teraz nie jest faza " + phase + " (jest " + round.getPhase() + ")");
        }
        if (round.getCurrentPlayer() != HUMAN) {
            throw new GameRuleException("Teraz ruch agenta");
        }
    }

    private GameMatch getMatch(Long matchId) {
        return matchRepository.findById(matchId)
                .orElseThrow(() -> new NotFoundException("Nie ma partii o id " + matchId));
    }

    // Buduje stan dla frontu i wysyła go przez WebSocket do podłączonych przeglądarek.
    private GameStateDto publish(GameSession session) {
        GameStateDto state = stateMapper.toDto(session);
        publisher.publish(state);
        return state;
    }
}

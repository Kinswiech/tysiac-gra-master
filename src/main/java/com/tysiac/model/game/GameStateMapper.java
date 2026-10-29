package com.tysiac.model.game;

import com.tysiac.engine.Card;
import com.tysiac.engine.Rank;
import com.tysiac.engine.CompletedTrick;
import com.tysiac.engine.GamePhase;
import com.tysiac.engine.Suit;
import com.tysiac.engine.ThousandMatch;
import com.tysiac.engine.ThousandRound;
import com.tysiac.model.game.dto.BidDto;
import com.tysiac.model.game.dto.CardDto;
import com.tysiac.model.game.dto.GameStateDto;
import com.tysiac.model.game.dto.MeldDto;
import com.tysiac.model.game.dto.TrickCardDto;
import com.tysiac.model.game.dto.TrickDto;
import com.tysiac.model.match.Seat;
import com.tysiac.model.round.RoundMapper;
import com.tysiac.model.round.dto.RoundSummaryDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

//Buduje stan gry dla frontendu, tylko informacje jawne dla człowieka.
@Component
@RequiredArgsConstructor
public class GameStateMapper {

    private static final int AGENT = Seat.AGENT.index();
    private static final int HUMAN = Seat.HUMAN.index();

    private final RoundMapper roundMapper;

    //Karta dla frontu: id, figura, kolor, symbol, czy czerwona, punkty
    public static CardDto toDto(Card card) {
        return new CardDto(card.id(), card.rank().getLabel(), card.suit().name(), card.suit().getSymbol(),
                card.suit().isRed(), card.points());
    }

    //Pełny stan gry z perspektywy człowieka
    public GameStateDto toDto(GameSession session) {
        ThousandMatch match = session.getMatch();
        ThousandRound round = session.round();
        boolean humanTurn = round.getCurrentPlayer() == HUMAN && !round.isDone();

        List<RoundSummaryDto> scoreTable = match.getHistory().stream().map(roundMapper::toDto).toList();
        RoundSummaryDto lastRound = round.isDone() && !scoreTable.isEmpty() ? scoreTable.getLast() : null;

        return new GameStateDto(
                session.getMatchId(),
                session.getPlayerNickname(),
                session.getStatus(),
                match.winner() == null ? null : Seat.of(match.winner()),
                match.getScore(HUMAN),
                match.getScore(AGENT),
                match.isOnBarrel(HUMAN),
                match.isOnBarrel(AGENT),
                match.getHistory().size() + (round.isDone() ? 0 : 1),
                Seat.of(round.getDealer()),
                round.getPhase(),
                round.isDone() ? null : Seat.of(round.getCurrentPlayer()),
                cards(sortedForDisplay(round.getHand(HUMAN))),
                round.getHand(AGENT).size(),
                musiki(round),
                round.getChosenMusik(),
                round.getBidHistory().stream().map(b -> new BidDto(Seat.of(b.player()), b.amount())).toList(),
                round.getBid(),
                round.getBidder() == null ? null : Seat.of(round.getBidder()),
                round.getContract(),
                humanTurn ? round.legalBids(HUMAN) : List.of(),
                humanTurn && round.getPhase() == GamePhase.DECLARING ? round.legalDeclarations() : List.of(),
                humanTurn ? round.legalMoves(HUMAN).stream().map(Card::id).toList() : List.of(),
                round.getTrump() == null ? null : round.getTrump().name(),
                round.getTrump() == null ? null : round.getTrump().getSymbol(),
                round.getMelds().stream().map(m -> meld(m.player(), m.suit())).toList(),
                round.getCurrentTrick().stream().map(pc -> new TrickCardDto(Seat.of(pc.player()), toDto(pc.card())))
                        .toList(),
                tricks(round),
                round.getTrickNumber(),
                lastRound,
                scoreTable);
    }

    //Musik wybiera się w ciemno: do wyboru oba są zakryte, potem odkryty jest tylko wzięty
    private List<List<CardDto>> musiki(ThousandRound round) {
        Integer chosen = round.getChosenMusik();
        List<List<CardDto>> result = new ArrayList<>();
        for (int i = 0; i < round.getMusiki().size(); i++) {
            result.add(chosen != null && chosen == i ? cards(round.getMusiki().get(i)) : null);
        }
        return result;
    }

    private List<CardDto> cards(List<Card> cards) {
        return cards.stream().map(GameStateMapper::toDto).toList();
    }

    private static final List<Suit> DISPLAY_SUIT_ORDER = List.of(Suit.HEARTS, Suit.CLUBS, Suit.DIAMONDS, Suit.SPADES);

    //Na ekranie: kolorami, w kolorze od najstarszej karty
    static List<Card> sortedForDisplay(List<Card> hand) {
        return hand.stream()
                .sorted(Comparator.comparingInt((Card c) -> DISPLAY_SUIT_ORDER.indexOf(c.suit()))
                        .thenComparing(Card::strength, Comparator.reverseOrder()))
                .toList();
    }

    //Zakończone lewy rozdania
    static List<TrickDto> tricks(ThousandRound round) {
        Set<ThousandRound.Meld> pending = new HashSet<>(round.getMelds());
        List<TrickDto> result = new ArrayList<>();
        List<CompletedTrick> history = round.getTrickHistory();
        for (int i = 0; i < history.size(); i++) {
            CompletedTrick trick = history.get(i);
            Card lead = trick.leadCard();
            ThousandRound.Meld candidate = new ThousandRound.Meld(trick.leadPlayer(), lead.suit());
            boolean meldRank = lead.rank() == Rank.KING || lead.rank() == Rank.QUEEN;
            MeldDto meld = meldRank && pending.remove(candidate) ? meld(trick.leadPlayer(), lead.suit()) : null;
            result.add(new TrickDto(i + 1, new TrickCardDto(Seat.of(trick.leadPlayer()), toDto(lead)),
                    new TrickCardDto(Seat.of(trick.responsePlayer()), toDto(trick.responseCard())),
                    Seat.of(trick.winner()), trick.points(), meld));
        }
        return result;
    }

    private static MeldDto meld(int player, Suit suit) {
        return new MeldDto(Seat.of(player), suit.name(), suit.getSymbol(), suit.getMeldPoints());
    }

}

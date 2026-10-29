package com.tysiac.service.match;

import com.tysiac.agent.AuctionHeuristic;
import com.tysiac.agent.GameAgent;
import com.tysiac.agent.HeuristicCardPlayer;
import com.tysiac.engine.GamePhase;
import com.tysiac.engine.GameRuleException;
import com.tysiac.exception.NotFoundException;
import com.tysiac.model.game.GameStateMapper;
import com.tysiac.model.game.dto.GameStateDto;
import com.tysiac.model.match.GameMatch;
import com.tysiac.model.match.MatchStatus;
import com.tysiac.model.match.Seat;
import com.tysiac.model.match.dto.CreateMatchRequest;
import com.tysiac.model.player.Player;
import com.tysiac.model.round.GameRound;
import com.tysiac.model.round.RoundMapper;
import com.tysiac.repository.match.GameMatchRepository;
import com.tysiac.repository.move.GameMoveRepository;
import com.tysiac.repository.round.GameRoundRepository;
import com.tysiac.service.agent.AgentFactory;
import com.tysiac.service.agent.AgentSelection;
import com.tysiac.service.player.PlayerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;
import java.util.Random;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Przebieg partii na prawdziwym silniku gry; baza danych i fabryka agentów są zamockowane.
@ExtendWith(MockitoExtension.class)
class MatchServiceTest {

    private static final long MATCH_ID = 1L;

    @Mock
    private PlayerService playerService;
    @Mock
    private AgentFactory agentFactory;
    @Mock
    private GameMatchRepository matchRepository;
    @Mock
    private GameRoundRepository roundRepository;
    @Mock
    private GameMoveRepository moveRepository;
    @Mock
    private GameStatePublisher publisher;

    private final GameSessionRegistry registry = new GameSessionRegistry();
    private final GameMatch storedMatch = new GameMatch();
    private MatchService service;

    @BeforeEach
    void setUp() {
        RoundMapper roundMapper = new RoundMapper();
        service = new MatchService(playerService, agentFactory, registry, matchRepository, roundRepository,
                moveRepository, new GameStateMapper(roundMapper), roundMapper, publisher);

        Player player = new Player("Kinga");
        ReflectionTestUtils.setField(player, "id", 7L);
        when(playerService.getEntity(7L)).thenReturn(player);
        when(agentFactory.create()).thenReturn(new AgentSelection(
                new GameAgent(new AuctionHeuristic(), new HeuristicCardPlayer()), "Agent heurystyczny", null));
        when(matchRepository.save(any(GameMatch.class))).thenAnswer(inv -> {
            GameMatch match = inv.getArgument(0);
            ReflectionTestUtils.setField(match, "id", MATCH_ID);
            return match;
        });
        lenient().when(matchRepository.findById(MATCH_ID)).thenReturn(Optional.of(storedMatch));
        lenient().when(roundRepository.save(any(GameRound.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private GameStateDto start() {
        return service.startMatch(new CreateMatchRequest(7L));
    }

    @Test
    @DisplayName("Nowa partia: zapis w bazie, rozdanie gotowe, kolej człowieka")
    void startsMatch() {
        GameStateDto state = start();

        assertThat(state.matchId()).isEqualTo(MATCH_ID);
        assertThat(state.status()).isEqualTo(MatchStatus.IN_PROGRESS);
        assertThat(state.turn()).isEqualTo(Seat.HUMAN);
        assertThat(state.hand()).hasSizeGreaterThanOrEqualTo(10);
        assertThat(state.musiki()).as("musiki zakryte w licytacji").containsOnlyNulls();
        verify(publisher).publish(any(GameStateDto.class));
    }

    @Test
    @DisplayName("Akcja w złej fazie gry jest odrzucana")
    void rejectsActionInWrongPhase() {
        start();

        assertThatThrownBy(() -> service.playCard(MATCH_ID, 0)).isInstanceOf(GameRuleException.class);
    }

    @Test
    @DisplayName("Po rozegraniu rozdania wynik i ruchy trafiają do bazy")
    void persistsFinishedRound() {
        GameStateDto state = start();
        Random random = new Random(3);

        while (state.phase() != GamePhase.FINISHED) {
            state = humanStep(state, random);
            assertMusikiHidden(state);
        }

        verify(roundRepository).save(any(GameRound.class));
        verify(moveRepository, atLeastOnce()).save(any());
        assertThat(state.scoreTable()).hasSize(1);
        assertThat(storedMatch.getRoundsPlayed()).isEqualTo(1);
        assertThat(storedMatch.getHumanScore()).isEqualTo(state.humanScore());
        assertThat(state.lastRound()).isNotNull();
        assertThat(state.tricks()).as("wszystkie lewy rozdania do przejrzenia").hasSize(10);
        assertThat(state.tricks()).extracting(t -> t.number()).containsExactly(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
    }

    @Test
    @DisplayName("Partia toczy się do 1000 pkt i kończy się z zapisanym zwycięzcą")
    void playsWholeMatch() {
        GameStateDto state = start();
        Random random = new Random(11);

        while (state.status() == MatchStatus.IN_PROGRESS) {
            state = state.phase() == GamePhase.FINISHED ? service.nextRound(MATCH_ID) : humanStep(state, random);
        }

        assertThat(state.status()).isEqualTo(MatchStatus.FINISHED);
        assertThat(Math.max(state.humanScore(), state.agentScore())).isGreaterThanOrEqualTo(1000);
        assertThat(storedMatch.getStatus()).isEqualTo(MatchStatus.FINISHED);
        assertThat(storedMatch.getFinishedAt()).isNotNull();
        assertThatThrownBy(() -> service.nextRound(MATCH_ID)).isInstanceOf(GameRuleException.class);
    }

    @Test
    @DisplayName("Przerwanie partii zapisuje status i usuwa ją z pamięci")
    void abandonsMatch() {
        start();

        GameStateDto state = service.abandon(MATCH_ID);

        assertThat(state.status()).isEqualTo(MatchStatus.ABANDONED);
        assertThat(storedMatch.getStatus()).isEqualTo(MatchStatus.ABANDONED);
        assertThatThrownBy(() -> service.getState(MATCH_ID)).isInstanceOf(NotFoundException.class);
    }

    // Musik w ciemno: przed wyborem oba zakryte, potem odkryty tylko wzięty - drugiego nikt nie widzi.
    private static void assertMusikiHidden(GameStateDto state) {
        assertThat(state.musiki()).hasSize(2);
        for (int i = 0; i < 2; i++) {
            boolean visible = state.musiki().get(i) != null;
            assertThat(visible).as("musik %d", i).isEqualTo(state.chosenMusik() != null && state.chosenMusik() == i);
        }
    }

    // "Gracz testowy": wykonuje losową legalną akcję w bieżącej fazie.
    private GameStateDto humanStep(GameStateDto s, Random random) {
        return switch (s.phase()) {
            case BIDDING -> service.bid(MATCH_ID, s.legalBids().get(random.nextInt(Math.min(3, s.legalBids().size()))));
            case MUSIK_CHOICE -> service.chooseMusik(MATCH_ID, random.nextInt(2));
            case DISCARDING -> service.discard(MATCH_ID, s.hand().stream().limit(2).map(c -> c.id()).toList());
            case DECLARING -> service.declare(MATCH_ID, s.legalDeclarations().getFirst());
            case PLAYING -> service.playCard(MATCH_ID, s.legalCardIds().get(random.nextInt(s.legalCardIds().size())));
            case FINISHED -> s;
        };
    }
}

package com.tysiac.service.stats;

import com.tysiac.model.match.GameMatch;
import com.tysiac.model.match.MatchMapper;
import com.tysiac.model.match.MatchStatus;
import com.tysiac.model.match.Seat;
import com.tysiac.model.player.Player;
import com.tysiac.model.stats.dto.PlayerStatsDto;
import com.tysiac.repository.match.GameMatchRepository;
import com.tysiac.repository.round.GameRoundRepository;
import com.tysiac.service.player.PlayerService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StatsServiceTest {

    @Mock
    private PlayerService playerService;
    @Mock
    private GameMatchRepository matchRepository;
    @Mock
    private GameRoundRepository roundRepository;

    @Spy
    private MatchMapper matchMapper = new MatchMapper();

    @InjectMocks
    private StatsService service;

    @Test
    @DisplayName("Statystyki gracza: procent wygranych i skuteczność kontraktów")
    void computesPlayerStats() {
        when(playerService.getEntity(1L)).thenReturn(new Player("Kinga"));
        when(matchRepository.countByPlayerIdAndStatus(1L, MatchStatus.FINISHED)).thenReturn(4L);
        when(matchRepository.countByPlayerIdAndStatusAndWinner(1L, MatchStatus.FINISHED, Seat.HUMAN)).thenReturn(3L);
        when(matchRepository.countByPlayerIdAndStatusAndWinner(1L, MatchStatus.FINISHED, Seat.AGENT)).thenReturn(1L);
        when(matchRepository.countByPlayerIdAndStatus(1L, MatchStatus.ABANDONED)).thenReturn(2L);
        when(roundRepository.countByMatchPlayerId(1L)).thenReturn(40L);
        when(roundRepository.countByMatchPlayerIdAndBidder(1L, Seat.HUMAN)).thenReturn(20L);
        when(roundRepository.countByMatchPlayerIdAndBidderAndContractMadeTrue(1L, Seat.HUMAN)).thenReturn(15L);
        when(roundRepository.averageHumanContract(1L)).thenReturn(125.0);
        when(roundRepository.averageHumanDelta(1L)).thenReturn(48.5);

        PlayerStatsDto stats = service.playerStats(1L);

        assertThat(stats.winRate()).isCloseTo(0.75, within(1e-9));
        assertThat(stats.contractSuccessRate()).isCloseTo(0.75, within(1e-9));
        assertThat(stats.matchesAbandoned()).isEqualTo(2);
        assertThat(stats.averagePointsPerRound()).isEqualTo(48.5);
    }

    @Test
    @DisplayName("Ostatnie partie gracza z wynikiem i zwycięzcą")
    void recentMatches() {
        GameMatch match = new GameMatch();
        match.setStatus(MatchStatus.FINISHED);
        match.setHumanScore(1020);
        match.setAgentScore(640);
        match.setWinner(Seat.HUMAN);
        when(playerService.getEntity(1L)).thenReturn(new Player("Kinga"));
        when(matchRepository.findTop20ByPlayerIdOrderByCreatedAtDesc(1L)).thenReturn(java.util.List.of(match));

        var matches = service.recentMatches(1L);

        assertThat(matches).singleElement().satisfies(m -> {
            assertThat(m.winner()).isEqualTo(Seat.HUMAN);
            assertThat(m.humanScore()).isEqualTo(1020);
        });
    }

    @Test
    @DisplayName("Brak danych nie powoduje dzielenia przez zero")
    void ratioHandlesZero() {
        assertThat(StatsService.ratio(0, 0)).isZero();
        assertThat(StatsService.ratio(1, 4)).isEqualTo(0.25);
    }
}

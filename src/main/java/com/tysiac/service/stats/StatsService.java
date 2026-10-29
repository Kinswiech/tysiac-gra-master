package com.tysiac.service.stats;

import com.tysiac.model.match.MatchMapper;
import com.tysiac.model.match.MatchStatus;
import com.tysiac.model.match.Seat;
import com.tysiac.model.match.dto.MatchSummaryDto;
import com.tysiac.model.player.Player;
import com.tysiac.model.stats.dto.PlayerStatsDto;
import com.tysiac.repository.match.GameMatchRepository;
import com.tysiac.repository.round.GameRoundRepository;
import com.tysiac.service.player.PlayerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Statystyki gracza liczone z zapisanych partii i rozdań.
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StatsService {

    private final PlayerService playerService;
    private final GameMatchRepository matchRepository;
    private final GameRoundRepository roundRepository;
    private final MatchMapper matchMapper;

    // Statystyki gracza: wygrane i przegrane partie, przerwane, rozdania, ugrane własne kontrakty, średni kontrakt i
    // średnio punktów na rozdanie.
    public PlayerStatsDto playerStats(Long playerId) {
        Player player = playerService.getEntity(playerId);
        long finished = matchRepository.countByPlayerIdAndStatus(playerId, MatchStatus.FINISHED);
        long won = matchRepository.countByPlayerIdAndStatusAndWinner(playerId, MatchStatus.FINISHED, Seat.HUMAN);
        long lost = matchRepository.countByPlayerIdAndStatusAndWinner(playerId, MatchStatus.FINISHED, Seat.AGENT);
        long abandoned = matchRepository.countByPlayerIdAndStatus(playerId, MatchStatus.ABANDONED);
        long rounds = roundRepository.countByMatchPlayerId(playerId);
        long contracts = roundRepository.countByMatchPlayerIdAndBidder(playerId, Seat.HUMAN);
        long made = roundRepository.countByMatchPlayerIdAndBidderAndContractMadeTrue(playerId, Seat.HUMAN);

        return new PlayerStatsDto(playerId, player.getNickname(), finished, won, lost, abandoned,
                ratio(won, finished), rounds, contracts, made, ratio(made, contracts),
                roundRepository.averageHumanContract(playerId), roundRepository.averageHumanDelta(playerId));
    }

    // 20 ostatnich partii gracza, najnowsze pierwsze.
    public List<MatchSummaryDto> recentMatches(Long playerId) {
        playerService.getEntity(playerId);
        return matchRepository.findTop20ByPlayerIdOrderByCreatedAtDesc(playerId).stream()
                .map(matchMapper::toSummary).toList();
    }

    static double ratio(long part, long total) {
        return total == 0 ? 0.0 : (double) part / total;
    }
}

package com.tysiac.model.stats.dto;

// Statystyki gracza: wygrane partie i skuteczność kontraktów.
public record PlayerStatsDto(Long playerId, String nickname, long matchesFinished, long matchesWon,
                             long matchesLost, long matchesAbandoned, double winRate, long roundsPlayed,
                             long contractsPlayed, long contractsMade, double contractSuccessRate,
                             double averageContract, double averagePointsPerRound) {
}

package com.tysiac.model.match.dto;

import com.tysiac.model.match.MatchStatus;
import com.tysiac.model.match.Seat;

import java.time.LocalDateTime;

// Partia na liście "Ostatnie partie" w statystykach.
public record MatchSummaryDto(Long id, MatchStatus status, int humanScore, int agentScore, Seat winner,
                              int roundsPlayed, LocalDateTime startedAt, LocalDateTime finishedAt) {
}

package com.tysiac.model.round.dto;

import com.tysiac.model.match.Seat;

// Wiersz tabeli wyników: rozbicie punktów rozdania i wynik partii po nim.
public record RoundSummaryDto(int roundNumber, Seat dealer, Seat bidder, int contract, boolean contractMade,
                              int humanCardPoints, int humanMeldPoints, int agentCardPoints, int agentMeldPoints,
                              int humanDelta, int agentDelta, int humanScoreAfter, int agentScoreAfter) {
}

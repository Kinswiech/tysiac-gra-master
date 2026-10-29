package com.tysiac.model.game.dto;

import com.tysiac.engine.GamePhase;
import com.tysiac.model.match.MatchStatus;
import com.tysiac.model.match.Seat;
import com.tysiac.model.round.dto.RoundSummaryDto;

import java.util.List;

// Pełny stan partii z perspektywy człowieka. Nie zawiera kart przeciwnika ani zakrytych musików - agent widzi
// tylko to, co człowiek, i odwrotnie.
public record GameStateDto(
        Long matchId,
        String playerNickname,
        MatchStatus status,
        Seat matchWinner,
        int humanScore,
        int agentScore,
        boolean humanOnBarrel,
        boolean agentOnBarrel,
        int roundNumber,
        Seat dealer,
        GamePhase phase,
        Seat turn,
        List<CardDto> hand,
        int agentHandSize,
        List<List<CardDto>> musiki,
        Integer chosenMusik,
        List<BidDto> bidHistory,
        int currentBid,
        Seat bidder,
        int contract,
        List<Integer> legalBids,
        List<Integer> legalDeclarations,
        List<Integer> legalCardIds,
        String trump,
        String trumpSymbol,
        List<MeldDto> melds,
        List<TrickCardDto> currentTrick,
        /* zakończone lewy bieżącego rozdania - do przeglądania wstecz */
        List<TrickDto> tricks,
        int trickNumber,
        RoundSummaryDto lastRound,
        List<RoundSummaryDto> scoreTable) {
}

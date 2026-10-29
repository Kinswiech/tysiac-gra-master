package com.tysiac.model.match.dto;

import jakarta.validation.constraints.NotNull;

// Nowa partia z agentem PPO.
public record CreateMatchRequest(
        @NotNull(message = "Podaj gracza") Long playerId) {
}

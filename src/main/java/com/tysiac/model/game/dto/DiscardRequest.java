package com.tysiac.model.game.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

// Odłożenie dokładnie 2 kart (ich id).
public record DiscardRequest(
        @NotNull(message = "Wybierz karty") @Size(min = 2, max = 2, message = "Trzeba odłożyć dokładnie 2 karty") List<Integer> cardIds) {
}

package com.tysiac.model.game.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

// Zagranie karty o podanym id (0-23).
public record PlayCardRequest(@NotNull(message = "Podaj kartę") @Min(value = 0, message = "Nieprawidłowa karta") @Max(value = 23, message = "Nieprawidłowa karta") Integer cardId) {
}

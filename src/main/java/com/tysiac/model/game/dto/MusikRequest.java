package com.tysiac.model.game.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

// Wybór musiku: 0 albo 1.
public record MusikRequest(@NotNull(message = "Wybierz musik") @Min(value = 0, message = "Musik ma numer 0 albo 1") @Max(value = 1, message = "Musik ma numer 0 albo 1") Integer index) {
}

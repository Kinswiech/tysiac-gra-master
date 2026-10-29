package com.tysiac.model.game.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

// Odzywka: 0 = pas, inaczej kwota (wielokrotność 10).
public record BidRequest(@NotNull(message = "Podaj kwotę") @Min(value = 0, message = "Kwota nie może być ujemna") Integer amount) {
}

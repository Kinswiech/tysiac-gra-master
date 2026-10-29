package com.tysiac.model.game.dto;

import com.tysiac.model.match.Seat;

// Karta zagrana do lewy i kto ją zagrał.
public record TrickCardDto(Seat seat, CardDto card) {
}

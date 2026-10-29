package com.tysiac.model.game.dto;

import com.tysiac.model.match.Seat;

// Meldunek: kto, w jakim kolorze i za ile punktów (♥ 100, ♦ 80, ♣ 60, ♠ 40).
public record MeldDto(Seat seat, String suit, String symbol, int points) {
}

package com.tysiac.model.game.dto;

import com.tysiac.model.match.Seat;

// Odzywka w licytacji; amount = 0 oznacza pas.
public record BidDto(Seat seat, int amount) {
}

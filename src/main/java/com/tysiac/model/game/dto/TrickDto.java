package com.tysiac.model.game.dto;

import com.tysiac.model.match.Seat;

// Zakończona lewa: obie karty, zwycięzca, punkty i ewentualny meldunek zgłoszony przy wyjściu.
public record TrickDto(int number, TrickCardDto lead, TrickCardDto response, Seat winner, int points, MeldDto meld) {
}

package com.tysiac.model.game.dto;

// Karta dla frontendu: id (0-23, jak w modelu), figura, kolor i jego symbol.
public record CardDto(int id, String rank, String suit, String symbol, boolean red, int points) {
}

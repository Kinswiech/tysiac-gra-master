package com.tysiac.model.game.dto;

import jakarta.validation.constraints.NotNull;

// Deklaracja: ile gracz zagra.
public record DeclareRequest(@NotNull(message = "Podaj kwotę") Integer amount) {
}

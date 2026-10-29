package com.tysiac.model.player.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// Nick i hasło - przy zakładaniu konta i przy logowaniu.
public record CreatePlayerRequest(
        @NotBlank(message = "Nick gracza nie może być pusty")
        @Size(min = 2, max = 20, message = "Nick musi mieć od 2 do 20 znaków")
        @Pattern(regexp = "[\\p{L}\\p{N}_ .-]+", message = "Nick może zawierać litery, cyfry, spację, _ . -")
        String nickname,
        @NotBlank(message = "Podaj hasło")
        @Size(min = 6, max = 64, message = "Hasło musi mieć od 6 do 64 znaków")
        String password) {
}

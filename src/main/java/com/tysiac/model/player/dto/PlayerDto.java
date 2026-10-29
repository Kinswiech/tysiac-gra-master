package com.tysiac.model.player.dto;

import java.time.LocalDateTime;

// Gracz w odpowiedziach API: id, nick, czy gość, data założenia konta.
public record PlayerDto(Long id, String nickname, boolean guest, LocalDateTime createdAt) {
}

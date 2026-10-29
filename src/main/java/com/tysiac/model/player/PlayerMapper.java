package com.tysiac.model.player;

import com.tysiac.model.player.dto.PlayerDto;
import org.springframework.stereotype.Component;

//Encja gracza - DTO
@Component
public class PlayerMapper {

    public PlayerDto toDto(Player player) {
        return new PlayerDto(player.getId(), player.getNickname(), player.isGuest(), player.getCreatedAt());
    }
}

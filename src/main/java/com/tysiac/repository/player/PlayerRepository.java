package com.tysiac.repository.player;

import com.tysiac.model.player.Player;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

//Dostęp do tabeli player; nick porównywany bez względu na wielkość liter
public interface PlayerRepository extends JpaRepository<Player, Long> {

    Optional<Player> findByNicknameIgnoreCase(String nickname);

    boolean existsByNicknameIgnoreCase(String nickname);
}

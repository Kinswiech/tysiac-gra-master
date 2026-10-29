package com.tysiac.repository.move;

import com.tysiac.model.move.GameMove;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

//Dostęp do tabeli game_move
public interface GameMoveRepository extends JpaRepository<GameMove, Long> {

    List<GameMove> findByRoundIdOrderBySeqAsc(Long roundId);
}

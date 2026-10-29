package com.tysiac.repository.match;

import com.tysiac.model.match.GameMatch;
import com.tysiac.model.match.MatchStatus;
import com.tysiac.model.match.Seat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Dostęp do tabeli game_match. Zapytania tworzy Spring Data z nazw metod (np. countByPlayerIdAndStatus).
public interface GameMatchRepository extends JpaRepository<GameMatch, Long> {

    long countByPlayerIdAndStatus(Long playerId, MatchStatus status);

    long countByPlayerIdAndStatusAndWinner(Long playerId, MatchStatus status, Seat winner);

    List<GameMatch> findTop20ByPlayerIdOrderByCreatedAtDesc(Long playerId);
}

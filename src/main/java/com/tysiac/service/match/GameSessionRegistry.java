package com.tysiac.service.match;

import com.tysiac.exception.NotFoundException;
import com.tysiac.model.game.GameSession;
import com.tysiac.model.match.MatchStatus;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// Aktywne partie w pamięci, kluczem jest id partii z bazy.
@Component
public class GameSessionRegistry {

    private final Map<Long, GameSession> sessions = new ConcurrentHashMap<>();

    // Dodaje trwającą partię do pamięci.
    public void register(GameSession session) {
        sessions.put(session.getMatchId(), session);
    }

    // Trwająca partia po id.
    public GameSession get(Long matchId) {
        GameSession session = sessions.get(matchId);
        if (session == null) {
            throw new NotFoundException("Partia " + matchId + " nie jest aktywna (zakończona albo serwer był restartowany)");
        }
        return session;
    }

    // Usuwa partię z pamięci (po przerwaniu).
    public void remove(Long matchId) {
        sessions.remove(matchId);
    }

    // Liczba trwających partii.
    public int activeCount() {
        return (int) sessions.values().stream()
                .filter(s -> s.getStatus() == MatchStatus.IN_PROGRESS).count();
    }
}

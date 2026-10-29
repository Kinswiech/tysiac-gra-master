package com.tysiac.service.match;

import com.tysiac.model.game.dto.GameStateDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

// Wysyła aktualny stan partii do klientów WebSocket, którzy ją obserwują.
@Slf4j
@Component
@RequiredArgsConstructor
public class GameStatePublisher {

    private final JsonMapper jsonMapper;
    private final Map<Long, Set<WebSocketSession>> subscribers = new ConcurrentHashMap<>();

    // Przypina połączenie WebSocket do partii.
    public void subscribe(Long matchId, WebSocketSession session) {
        subscribers.computeIfAbsent(matchId, id -> ConcurrentHashMap.newKeySet()).add(session);
    }

    // Odpina zamknięte połączenie.
    public void unsubscribe(WebSocketSession session) {
        subscribers.values().forEach(sessions -> sessions.remove(session));
    }

    // Wysyła nowy stan partii (JSON) do wszystkich połączeń tej partii.
    public void publish(GameStateDto state) {
        Set<WebSocketSession> sessions = subscribers.get(state.matchId());
        if (sessions == null || sessions.isEmpty()) {
            return;
        }
        TextMessage message = new TextMessage(jsonMapper.writeValueAsString(state));
        for (WebSocketSession session : sessions) {
            send(session, message);
        }
    }

    private void send(WebSocketSession session, TextMessage message) {
        if (!session.isOpen()) {
            unsubscribe(session);
            return;
        }
        try {
            synchronized (session) {
                session.sendMessage(message);
            }
        } catch (IOException e) {
            log.debug("Nie udało się wysłać stanu przez WebSocket: {}", e.getMessage());
            unsubscribe(session);
        }
    }
}

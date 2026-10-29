package com.tysiac.controller.match;

import com.tysiac.service.match.GameStatePublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

//Klient łączy się z /ws/matches?matchId={id} i dostaje JSON ze stanem partii po każdej zmianie
@Component
@RequiredArgsConstructor
public class GameWebSocketHandler extends TextWebSocketHandler {

    private final GameStatePublisher publisher;

    //Klient podłącza się do partii, od teraz dostaje każdy nowy stan
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        Long matchId = matchId(session.getUri());
        if (matchId == null) {
            session.close(CloseStatus.BAD_DATA.withReason("Brak parametru matchId"));
            return;
        }
        publisher.subscribe(matchId, session);
    }

    //Klient się rozłączył, przestajemy wysyłać mu stan
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        publisher.unsubscribe(session);
    }

    private static Long matchId(URI uri) {
        if (uri == null) {
            return null;
        }
        String value = UriComponentsBuilder.fromUri(uri).build().getQueryParams().getFirst("matchId");
        try {
            return value == null ? null : Long.valueOf(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}

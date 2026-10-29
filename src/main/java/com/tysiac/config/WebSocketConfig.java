package com.tysiac.config;

import com.tysiac.controller.match.GameWebSocketHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

//WebSocket ze stanem partii: ws://host/ws/matches?matchId={id}.
@Configuration
@EnableWebSocket
@RequiredArgsConstructor
public class WebSocketConfig implements WebSocketConfigurer {

    private final GameWebSocketHandler gameWebSocketHandler;

    @Value("${tysiac.cors.allowed-origins}")
    private String[] allowedOrigins;

    //Rejestruje kanał /ws/matches?matchId=..., którym serwer wysyła nowy stan partii.
    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(gameWebSocketHandler, "/ws/matches").setAllowedOrigins(allowedOrigins);
    }
}

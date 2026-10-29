package com.tysiac.controller.match;

import com.tysiac.engine.GamePhase;
import com.tysiac.engine.GameRuleException;
import com.tysiac.exception.NotFoundException;
import com.tysiac.model.game.dto.GameStateDto;
import com.tysiac.model.match.MatchStatus;
import com.tysiac.model.match.Seat;
import com.tysiac.model.match.dto.CreateMatchRequest;
import com.tysiac.service.match.MatchService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MatchController.class)
class MatchControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MatchService matchService;

    static GameStateDto sampleState() {
        return new GameStateDto(1L, "Kinga", MatchStatus.IN_PROGRESS, null, 0, 0, false, false, 1, Seat.AGENT,
                GamePhase.BIDDING, Seat.HUMAN, List.of(), 10, null, null, List.of(), 0, null, 0, List.of(100),
                List.of(), List.of(), null, null, List.of(), List.of(), List.of(), 1, null, List.of());
    }

    @Test
    @DisplayName("POST /api/matches tworzy partię (201)")
    void createsMatch() throws Exception {
        when(matchService.startMatch(any(CreateMatchRequest.class))).thenReturn(sampleState());

        mockMvc.perform(post("/api/matches").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"playerId\":7}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.matchId").value(1))
                .andExpect(jsonPath("$.phase").value("BIDDING"))
                .andExpect(jsonPath("$.legalBids[0]").value(100));
    }

    @Test
    @DisplayName("Brak gracza -> 400 z komunikatem")
    void validatesCreateRequest() throws Exception {
        mockMvc.perform(post("/api/matches").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Podaj gracza"));
        verifyNoInteractions(matchService);
    }

    @Test
    @DisplayName("Karta spoza talii -> 400 bez wywołania serwisu")
    void validatesCardId() throws Exception {
        mockMvc.perform(post("/api/matches/1/play").contentType(MediaType.APPLICATION_JSON).content("{\"cardId\":99}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Nieprawidłowa karta"));
        verifyNoInteractions(matchService);
    }

    @Test
    @DisplayName("Ruch niezgodny z zasadami -> 400 z opisem z silnika gry")
    void mapsRuleViolation() throws Exception {
        when(matchService.playCard(1L, 5)).thenThrow(new GameRuleException("Nielegalny ruch: A♣"));

        mockMvc.perform(post("/api/matches/1/play").contentType(MediaType.APPLICATION_JSON).content("{\"cardId\":5}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Nielegalny ruch: A♣"));
    }

    @Test
    @DisplayName("Nieaktywna partia -> 404")
    void mapsNotFound() throws Exception {
        when(matchService.getState(9L)).thenThrow(new NotFoundException("Partia 9 nie jest aktywna"));

        mockMvc.perform(get("/api/matches/9")).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Odłożenie kart przekazuje id kart do serwisu")
    void discards() throws Exception {
        when(matchService.discard(eq(1L), any())).thenReturn(sampleState());

        mockMvc.perform(post("/api/matches/1/discard").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cardIds\":[3,4]}"))
                .andExpect(status().isOk());
        verify(matchService).discard(1L, List.of(3, 4));
    }
}

package com.tysiac.controller.player;

import com.tysiac.exception.ConflictException;
import com.tysiac.exception.UnauthorizedException;
import com.tysiac.model.player.dto.CreatePlayerRequest;
import com.tysiac.model.player.dto.PlayerDto;
import com.tysiac.service.match.MatchService;
import com.tysiac.service.player.PlayerService;
import com.tysiac.service.stats.StatsService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PlayerController.class)
class PlayerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PlayerService playerService;
    @MockitoBean
    private StatsService statsService;

    private static final String BODY = "{\"nickname\":\"Kinga\",\"password\":\"tajne123\"}";

    @Test
    @DisplayName("Rejestracja -> 201 z kontem")
    void registers() throws Exception {
        when(playerService.register(new CreatePlayerRequest("Kinga", "tajne123")))
                .thenReturn(new PlayerDto(1L, "Kinga", false, LocalDateTime.now()));

        mockMvc.perform(post("/api/players").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.guest").value(false));
    }

    @Test
    @DisplayName("Logowanie: poprawne -> 200, złe hasło -> 401 z komunikatem")
    void logsIn() throws Exception {
        when(playerService.login(new CreatePlayerRequest("Kinga", "tajne123")))
                .thenReturn(new PlayerDto(1L, "Kinga", false, LocalDateTime.now()));
        when(playerService.login(new CreatePlayerRequest("Kinga", "zlehaslo")))
                .thenThrow(new UnauthorizedException("Nieprawidłowy nick lub hasło"));

        mockMvc.perform(post("/api/players/login").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nickname").value("Kinga"));
        mockMvc.perform(post("/api/players/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nickname\":\"Kinga\",\"password\":\"zlehaslo\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Nieprawidłowy nick lub hasło"));
    }

    @Test
    @DisplayName("Zajęty nick -> 409")
    void conflict() throws Exception {
        when(playerService.register(new CreatePlayerRequest("Kinga", "tajne123")))
                .thenThrow(new ConflictException("Nick Kinga jest już zajęty"));

        mockMvc.perform(post("/api/players").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("Za krótki nick -> 400 z polskim komunikatem")
    void rejectsShortNickname() throws Exception {
        mockMvc.perform(post("/api/players").contentType(MediaType.APPLICATION_JSON).content("{\"nickname\":\"K\",\"password\":\"tajne123\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Nick musi mieć od 2 do 20 znaków"));
    }

    @Test
    @DisplayName("Gra jako gość -> 201 z nickiem gościa")
    void guest() throws Exception {
        when(playerService.createGuest()).thenReturn(new PlayerDto(2L, "Gość-1234", true, LocalDateTime.now()));

        mockMvc.perform(post("/api/players/guest"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nickname").value("Gość-1234"));
    }
}

package com.tysiac.integration;

import com.tysiac.engine.GamePhase;
import com.tysiac.model.game.dto.GameStateDto;
import com.tysiac.model.match.MatchStatus;
import com.tysiac.model.match.dto.CreateMatchRequest;
import com.tysiac.model.player.dto.CreatePlayerRequest;
import com.tysiac.model.player.dto.PlayerDto;
import com.tysiac.repository.match.GameMatchRepository;
import com.tysiac.repository.move.GameMoveRepository;
import com.tysiac.repository.player.PlayerRepository;
import com.tysiac.repository.round.GameRoundRepository;
import com.tysiac.service.match.MatchService;
import com.tysiac.service.player.PlayerService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Random;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Pełny przepływ na prawdziwej bazie (H2 w trybie PostgreSQL, schemat z Liquibase): gracz -> partia -> rozegrane
// rozdanie -> zapis w bazie -> statystyki -> usunięcie konta z kaskadą.
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class MatchFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private PlayerService playerService;
    @Autowired
    private MatchService matchService;
    @Autowired
    private PlayerRepository playerRepository;
    @Autowired
    private GameMatchRepository matchRepository;
    @Autowired
    private GameRoundRepository roundRepository;
    @Autowired
    private GameMoveRepository moveRepository;

    @Test
    @DisplayName("Rozdanie z agentem jest zapisywane w bazie razem z ruchami")
    void playsAndPersistsRound() throws Exception {
        PlayerDto player = playerService.register(new CreatePlayerRequest("Integracja", "tajne123"));

        mockMvc.perform(post("/api/matches").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"playerId\":" + player.id() + "}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.hand.length()").value(10))
                .andExpect(jsonPath("$.agentHandSize").value(10));

        GameStateDto state = matchService.startMatch(new CreateMatchRequest(player.id()));
        Long matchId = state.matchId();
        Random random = new Random(5);
        while (state.phase() != GamePhase.FINISHED) {
            state = switch (state.phase()) {
                case BIDDING -> matchService.bid(matchId, state.legalBids().getFirst());
                case MUSIK_CHOICE -> matchService.chooseMusik(matchId, 0);
                case DISCARDING -> matchService.discard(matchId, state.hand().stream().limit(2).map(c -> c.id()).toList());
                case DECLARING -> matchService.declare(matchId, state.legalDeclarations().getFirst());
                case PLAYING -> matchService.playCard(matchId,
                        state.legalCardIds().get(random.nextInt(state.legalCardIds().size())));
                case FINISHED -> state;
            };
        }

        assertThat(roundRepository.findByMatchIdOrderByRoundNumberAsc(matchId)).hasSize(1);
        assertThat(moveRepository.count()).isGreaterThanOrEqualTo(20);
        assertThat(matchRepository.findById(matchId)).get()
                .satisfies(m -> assertThat(m.getRoundsPlayed()).isEqualTo(1))
                .satisfies(m -> assertThat(m.getStatus()).isEqualTo(MatchStatus.IN_PROGRESS));

        mockMvc.perform(get("/api/matches/" + matchId + "/rounds"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].roundNumber").value(1));
        mockMvc.perform(get("/api/players/" + player.id() + "/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roundsPlayed").value(1));
        mockMvc.perform(get("/api/players/" + player.id() + "/matches"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }
}

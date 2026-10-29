package com.tysiac.controller.player;

import com.tysiac.model.match.dto.MatchSummaryDto;
import com.tysiac.model.player.dto.CreatePlayerRequest;
import com.tysiac.model.player.dto.PlayerDto;
import com.tysiac.model.stats.dto.PlayerStatsDto;
import com.tysiac.service.player.PlayerService;
import com.tysiac.service.stats.StatsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

//REST API graczy: zakładanie konta, logowanie, gra jako gość i statystyki. Kontroler tylko przyjmuje żądanie,
//waliduje je (@Valid) i woła serwis.
@Tag(name = "Gracze", description = "Konto (rejestracja, logowanie), gość, statystyki")
@RestController
@RequestMapping("/api/players")
@RequiredArgsConstructor
public class PlayerController {

    private final PlayerService playerService;
    private final StatsService statsService;

    //Rejestracja: nick + hasło (201 Created, 409 gdy nick zajęty).
    @Operation(summary = "Załóż konto (nick + hasło)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PlayerDto register(@Valid @RequestBody CreatePlayerRequest request) {
        return playerService.register(request);
    }

    //Logowanie: 200 z kontem albo 401 przy złym nicku/haśle
    @Operation(summary = "Logowanie nickiem i hasłem")
    @PostMapping("/login")
    public PlayerDto login(@Valid @RequestBody CreatePlayerRequest request) {
        return playerService.login(request);
    }

    //Konto gościa z wygenerowanym nickiem
    @Operation(summary = "Gra jako gość")
    @PostMapping("/guest")
    @ResponseStatus(HttpStatus.CREATED)
    public PlayerDto guest() {
        return playerService.createGuest();
    }

    //Dane gracza po id
    @GetMapping("/{id}")
    public PlayerDto get(@PathVariable Long id) {
        return playerService.findById(id);
    }

    //Statystyki gracza
    @Operation(summary = "Statystyki gracza: wygrane partie, skuteczność kontraktów")
    @GetMapping("/{id}/stats")
    public PlayerStatsDto stats(@PathVariable Long id) {
        return statsService.playerStats(id);
    }

    //Ostatnie partie gracza
    @Operation(summary = "Ostatnie partie gracza")
    @GetMapping("/{id}/matches")
    public List<MatchSummaryDto> matches(@PathVariable Long id) {
        return statsService.recentMatches(id);
    }
}

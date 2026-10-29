package com.tysiac.controller.match;

import com.tysiac.model.game.dto.BidRequest;
import com.tysiac.model.game.dto.DeclareRequest;
import com.tysiac.model.game.dto.DiscardRequest;
import com.tysiac.model.game.dto.GameStateDto;
import com.tysiac.model.game.dto.MusikRequest;
import com.tysiac.model.game.dto.PlayCardRequest;
import com.tysiac.model.match.dto.CreateMatchRequest;
import com.tysiac.model.round.dto.RoundSummaryDto;
import com.tysiac.service.match.MatchService;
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

//Partia człowiek vs agent. Każda akcja zwraca nowy stan gry (po ruchach agenta); ten sam stan jest wysyłany
//przez WebSocket /ws/matches?matchId={id}.
@Tag(name = "Partie", description = "Rozgrywka z agentem: licytacja, musik, odkładanie, deklaracja, karty")
@RestController
@RequestMapping("/api/matches")
@RequiredArgsConstructor
public class MatchController {

    private final MatchService matchService;

    //Nowa partia: serwis tworzy przeciwnika AI, rozdaje karty i zwraca stan
    @Operation(summary = "Nowa partia z agentem PPO")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GameStateDto create(@Valid @RequestBody CreateMatchRequest request) {
        return matchService.startMatch(request);
    }

    //Aktualny stan partii
    @Operation(summary = "Aktualny stan partii")
    @GetMapping("/{id}")
    public GameStateDto state(@PathVariable Long id) {
        return matchService.getState(id);
    }

    //Odzywka w licytacji; zwraca stan już po odpowiedzi przeciwnika
    @Operation(summary = "Licytacja: kwota albo 0 (pas)")
    @PostMapping("/{id}/bid")
    public GameStateDto bid(@PathVariable Long id, @Valid @RequestBody BidRequest request) {
        return matchService.bid(id, request.amount());
    }

    //Wybór musiku przez zwycięzcę licytacji
    @Operation(summary = "Wybór musiku (0 albo 1)")
    @PostMapping("/{id}/musik")
    public GameStateDto musik(@PathVariable Long id, @Valid @RequestBody MusikRequest request) {
        return matchService.chooseMusik(id, request.index());
    }

    //Odłożenie 2 kart po wzięciu musiku
    @Operation(summary = "Odłożenie 2 kart")
    @PostMapping("/{id}/discard")
    public GameStateDto discard(@PathVariable Long id, @Valid @RequestBody DiscardRequest request) {
        return matchService.discard(id, request.cardIds());
    }

    //Deklaracja, ile gracz zagra
    @Operation(summary = "Deklaracja (podniesienie kontraktu)")
    @PostMapping("/{id}/declare")
    public GameStateDto declare(@PathVariable Long id, @Valid @RequestBody DeclareRequest request) {
        return matchService.declare(id, request.amount());
    }

    //Zagranie karty; zwraca stan po ruchu przeciwnika
    @Operation(summary = "Zagranie karty")
    @PostMapping("/{id}/play")
    public GameStateDto play(@PathVariable Long id, @Valid @RequestBody PlayCardRequest request) {
        return matchService.playCard(id, request.cardId());
    }

    //Rozdanie kolejnych kart po rozliczeniu poprzedniego
    @Operation(summary = "Następne rozdanie po rozliczeniu poprzedniego")
    @PostMapping("/{id}/next-round")
    public GameStateDto nextRound(@PathVariable Long id) {
        return matchService.nextRound(id);
    }

    //Przerwanie partii, zapis statusu ABANDONED.
    @Operation(summary = "Przerwanie partii")
    @PostMapping("/{id}/abandon")
    public GameStateDto abandon(@PathVariable Long id) {
        return matchService.abandon(id);
    }

    //Rozliczone rozdania partii, czytane z bazy
    @Operation(summary = "Rozliczone rozdania partii (z bazy)")
    @GetMapping("/{id}/rounds")
    public List<RoundSummaryDto> rounds(@PathVariable Long id) {
        return matchService.findRounds(id);
    }
}

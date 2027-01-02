package ru.pulsecore.app.tournament.api.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.pulsecore.app.player.api.dto.response.TopLeagueResponse;
import ru.pulsecore.app.tournament.api.TournamentApi;
import ru.pulsecore.app.tournament.api.dto.request.LeaderboardRequest;
import ru.pulsecore.app.tournament.application.leaderboard.LeaderboardService;
import ru.pulsecore.app.shared.security.CurrentPlayer;
import ru.pulsecore.app.shared.security.PlayerPrincipal;

@Tag(name = "Tournament", description = "Главная страница, зал славы и топы")
@RestController
@RequestMapping(TournamentApi.BASE_PATH)
@RequiredArgsConstructor
public class LeaderboardController {

    private final LeaderboardService leaderboardService;

    @Operation(summary = "Топ всех лиг (пресет или кастом)")
    @GetMapping(TournamentApi.TOP_ALL)
    public ResponseEntity<TopLeagueResponse> getTopAll(
            @CurrentPlayer PlayerPrincipal principal,
            @PathVariable(required = false) String period,
            @Valid LeaderboardRequest request) {

        return ResponseEntity.ok(
                leaderboardService.getTopAllLeagues(
                        period, request.start(), request.end(), request.city(), principal.playerId())
        );
    }

    @Operation(summary = "Топ по конкретной лиге (пресет или кастом)")
    @GetMapping(TournamentApi.TOP_BY_LEAGUE)
    public ResponseEntity<TopLeagueResponse> getTopByLeague(
            @CurrentPlayer PlayerPrincipal principal,
            @PathVariable(required = false) String period,
            @PathVariable String league,
            @Valid LeaderboardRequest request) {

        return ResponseEntity.ok(
                leaderboardService.getTopByLeague(
                        period, request.start(), request.end(), league, request.city(), principal.playerId())
        );
    }
}
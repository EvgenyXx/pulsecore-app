package ru.pulsecore.app.tournament.api.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.pulsecore.app.player.api.dto.response.LastResultDto;
import ru.pulsecore.app.player.api.dto.response.SumResponse;
import ru.pulsecore.app.shared.security.CurrentPlayer;
import ru.pulsecore.app.shared.security.PlayerPrincipal;
import ru.pulsecore.app.tournament.api.TournamentApi;
import ru.pulsecore.app.tournament.api.dto.request.SumRequest;
import ru.pulsecore.app.tournament.application.earnings.sum.EarningsService;

import java.util.Map;
import java.util.UUID;


@Tag(name = "Tournament", description = "Сумма за период и редактирование результатов")
@RestController
@RequestMapping(TournamentApi.BASE_PATH)
@RequiredArgsConstructor
public class EarningsController {

    private final EarningsService sumService;


    @Operation(summary = "Последний результат игрока")
    @GetMapping(TournamentApi.DASHBOARD)
    public ResponseEntity<LastResultDto> getLastResult(@PathVariable UUID id) {
        return ResponseEntity.ok(sumService.getLastResult(id));
    }

    @Operation(summary = "Получить сумму за период")
    @GetMapping(TournamentApi.SUM)
    public ResponseEntity<SumResponse> getSumById(
            @CurrentPlayer PlayerPrincipal principal,
            @Valid @ModelAttribute SumRequest request,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        return ResponseEntity.ok(sumService.getSum(
                principal.playerId(),
                request.start(),
                request.end(),
                page,
                size
        ));
    }

    @Operation(summary = "Обновить результат турнира")
    @PutMapping(TournamentApi.UPDATE_RESULT)
    public ResponseEntity<Map<String, String>> updateResult(
            @PathVariable Long id,
            @RequestBody Map<String, Double> body) {
        sumService.updateResult(
                id,
                body.get(TournamentApi.PARAM_AMOUNT),
                body.get(TournamentApi.PARAM_BONUS));
        return ResponseEntity.ok(Map.of(TournamentApi.RESP_MESSAGE, TournamentApi.RESP_OK));
    }
}
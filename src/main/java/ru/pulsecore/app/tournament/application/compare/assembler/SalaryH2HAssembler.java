package ru.pulsecore.app.tournament.application.compare.assembler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.pulsecore.app.tournament.api.dto.response.SalaryH2HPlayerDto;
import ru.pulsecore.app.tournament.infrastructure.exception.PlayerStatsNotFoundException;
import ru.pulsecore.app.tournament.infrastructure.repository.projection.PlayerCompareResponse;
import ru.pulsecore.app.tournament.infrastructure.repository.projection.PlayerMatchStatsProjection;
import ru.pulsecore.app.tournament.infrastructure.repository.projection.PlayerTopStatsProjection;
import ru.pulsecore.app.shared.util.PlayerNameUtils;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class SalaryH2HAssembler {

    private static final double PERCENT_MULTIPLIER = 100.0;
    private static final double ROUNDING_FACTOR = 10.0;

    public SalaryH2HPlayerDto assemblePlayerDto(
            String name,
            List<PlayerCompareResponse> moneyStats,
            List<PlayerMatchStatsProjection> matchStats,
            Map<UUID, PlayerTopStatsProjection> placeStats) {

        PlayerCompareResponse money = findMoneyStats(name, moneyStats);
        PlayerMatchStatsProjection match = findMatchStats(name, matchStats);
        PlayerTopStatsProjection place = placeStats.get(money.getPlayerId());

        long totalMatches = extractTotalMatches(match);
        long wins = extractWins(match);
        double winrate = calculateWinrate(wins, totalMatches);

        return SalaryH2HPlayerDto.builder()
                .name(PlayerNameUtils.shortName(name))
                .league(money.getPrimaryLeague())
                .tournamentsCount(money.getTournaments())
                .totalAmount(money.getTotalAmount())
                .avgAmount(money.getAverageAmount())
                .winratePercent(round(winrate))
                .firstPlaces(extractPlaces(place, Place.FIRST))
                .secondPlaces(extractPlaces(place, Place.SECOND))
                .thirdPlaces(extractPlaces(place, Place.THIRD))
                .fourthPlaces(extractPlaces(place, Place.FOURTH))
                .build();
    }

    private PlayerCompareResponse findMoneyStats(String name, List<PlayerCompareResponse> moneyStats) {
        return moneyStats.stream()
                .filter(m -> m.getPlayerName().equalsIgnoreCase(name))
                .findFirst()
                .orElseThrow(() -> {
                    log.warn("Нет данных о заработке для игрока: {}", name);
                    return new PlayerStatsNotFoundException(name);
                });
    }

    private PlayerMatchStatsProjection findMatchStats(String name, List<PlayerMatchStatsProjection> matchStats) {
        return matchStats.stream()
                .filter(m -> m.getPlayerName().equalsIgnoreCase(name))
                .findFirst()
                .orElseThrow(() -> {
                    log.warn("Нет данных о матчах для игрока: {}", name);
                    return new PlayerStatsNotFoundException(name);
                });
    }

    private long extractTotalMatches(PlayerMatchStatsProjection match) {
        return match.getTotalMatches() != null ? match.getTotalMatches() : 0;
    }

    private long extractWins(PlayerMatchStatsProjection match) {
        return match.getWins() != null ? match.getWins() : 0;
    }

    private double calculateWinrate(long wins, long totalMatches) {
        if (totalMatches == 0) return 0.0;
        return ((double) wins / totalMatches) * PERCENT_MULTIPLIER;
    }

    private double round(double value) {
        return Math.round(value * ROUNDING_FACTOR) / ROUNDING_FACTOR;
    }

    private Long extractPlaces(PlayerTopStatsProjection place, Place p) {
        if (place == null) return 0L;
        return switch (p) {
            case FIRST -> place.getFirstPlaces() != null ? place.getFirstPlaces() : 0L;
            case SECOND -> place.getSecondPlaces() != null ? place.getSecondPlaces() : 0L;
            case THIRD -> place.getThirdPlaces() != null ? place.getThirdPlaces() : 0L;
            case FOURTH -> place.getFourthPlaces() != null ? place.getFourthPlaces() : 0L;
        };
    }

    private enum Place { FIRST, SECOND, THIRD, FOURTH }
}
package ru.pulsecore.app.tournament.application.mapping.helper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.pulsecore.app.player.api.dto.response.DetailPeriod;
import ru.pulsecore.app.tournament.domain.entity.TopPlayersView;
import ru.pulsecore.app.tournament.infrastructure.repository.projection.PlayerLeaguePlaceStatsProjection;
import ru.pulsecore.app.tournament.infrastructure.repository.projection.PlayerMatchStatsProjection;
import ru.pulsecore.app.tournament.infrastructure.repository.projection.PlayerTopStatsProjection;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class TopPlayerDetailFactory {

    private final TopPlayerMetricsCalculator calculator;

    public DetailPeriod create(
            TopPlayersView view,
            Map<UUID, PlayerTopStatsProjection> moneyStats,
            Map<UUID, List<PlayerLeaguePlaceStatsProjection>> leaguePlaceStats,
            Map<String, PlayerMatchStatsProjection> matchStats,
            Map<String, Double> leagueAvgCheck
    ) {
        PlayerTopStatsProjection money = moneyStats.get(view.getPlayerId());
        PlayerMatchStatsProjection matches = matchStats.get(view.getName().toLowerCase());

        long totalMatches = longValue(matches != null ? matches.getTotalMatches() : null);
        long wins = longValue(matches != null ? matches.getWins() : null);
        long loses = Math.max(0, totalMatches - wins);

        long firstPlaces = longValue(money != null ? money.getFirstPlaces() : null);
        long secondPlaces = longValue(money != null ? money.getSecondPlaces() : null);
        long thirdPlaces = longValue(money != null ? money.getThirdPlaces() : null);
        long fourthPlaces = longValue(money != null ? money.getFourthPlaces() : null);

        double totalAmount = money != null && money.getTotalAmount() != null ? money.getTotalAmount() : 0.0;
        double averageAmount = money != null && money.getAverageAmount() != null ? money.getAverageAmount() : 0.0;
        long tournaments = longValue(money != null ? money.getTournaments() : null);

        int winrate = calculator.winrate(wins, totalMatches);
        Double placeScore = calculator.leagueAdjustedPlaceScore(leaguePlaceStats.get(view.getPlayerId()));
        Double diffPercent = calculator.leagueAvgDiffPercent(
                averageAmount, tournaments, leagueAvgCheck.get(view.getPrimaryLeague()));

        return new DetailPeriod(
                totalAmount,
                averageAmount,
                tournaments,
                totalMatches,
                wins,
                loses,
                winrate,
                firstPlaces,
                secondPlaces,
                thirdPlaces,
                fourthPlaces,
                placeScore,
                diffPercent
        );
    }

    private long longValue(Long value) {
        return value != null ? value : 0L;
    }
}
package ru.pulsecore.app.tournament.application.mapping.helper;

import org.springframework.stereotype.Component;
import ru.pulsecore.app.tournament.infrastructure.repository.projection.PlayerLeaguePlaceStatsProjection;

import java.util.List;

@Component
public class TopPlayerMetricsCalculator {

    public int winrate(long wins, long totalMatches) {
        if (totalMatches <= 0) {
            return 0;
        }
        return (int) Math.round(wins * 100.0 / totalMatches);
    }

    public Double leagueAvgDiffPercent(double averageAmount, long tournaments, Double leagueAvg) {
        if (tournaments <= 0 || leagueAvg == null || leagueAvg <= 0) {
            return null;
        }
        return roundOneDecimal((averageAmount - leagueAvg) / leagueAvg * 100.0);
    }

    public Double leagueAdjustedPlaceScore(List<PlayerLeaguePlaceStatsProjection> stats) {
        if (stats == null || stats.isEmpty()) {
            return null;
        }

        double totalScore = 0.0;
        long totalPlaces = 0L;

        for (PlayerLeaguePlaceStatsProjection stat : stats) {
            double adjustment = LeagueRatingConfig.adjustmentFor(stat.getLeague());

            long first = valueOrZero(stat.getFirstPlaces());
            long second = valueOrZero(stat.getSecondPlaces());
            long third = valueOrZero(stat.getThirdPlaces());
            long fourth = valueOrZero(stat.getFourthPlaces());

            totalScore += first * placeScore(1, adjustment);
            totalScore += second * placeScore(2, adjustment);
            totalScore += third * placeScore(3, adjustment);
            totalScore += fourth * placeScore(4, adjustment);

            totalPlaces += first + second + third + fourth;
        }

        if (totalPlaces == 0) {
            return null;
        }

        return roundOneDecimal(totalScore / totalPlaces);
    }

    private double placeScore(int place, double adjustment) {
        double adjustedPlace = place + adjustment;
        return Math.max(0.0, Math.min(100.0, 125.0 - 25.0 * adjustedPlace));
    }

    private long valueOrZero(Long value) {
        return value != null ? value : 0L;
    }

    private double roundOneDecimal(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}

package ru.pulsecore.app.tournament.application.mapping.helper;

import ru.pulsecore.app.player.api.dto.response.DetailPeriod;

public final class TopPlayerMapperHelper {

    private TopPlayerMapperHelper() {
    }

    public static Integer calculateWinrate(DetailPeriod dp) {
        if (dp == null
                || dp.matchesCount() == null
                || dp.matchesCount() == 0
                || dp.wins() == null) {
            return 0;
        }

        return (int) Math.round(dp.wins() * 100.0 / dp.matchesCount());
    }

    public static Integer calculateStrengthRating(DetailPeriod dp) {
        if (dp == null) {
            return 0;
        }

        double placeScore = dp.leagueAdjustedPlaceScore() != null
                ? dp.leagueAdjustedPlaceScore()
                : calculateLegacyPlaceScore(dp);

        double winrate = dp.winrate() != null ? dp.winrate() : 0;

        return (int) Math.round(placeScore * 0.7 + winrate * 0.3);
    }

    private static double calculateLegacyPlaceScore(DetailPeriod dp) {
        long first = dp.firstPlaces() != null ? dp.firstPlaces() : 0;
        long second = dp.secondPlaces() != null ? dp.secondPlaces() : 0;
        long third = dp.thirdPlaces() != null ? dp.thirdPlaces() : 0;
        long fourth = dp.fourthPlaces() != null ? dp.fourthPlaces() : 0;

        long totalPlaces = first + second + third + fourth;

        if (totalPlaces == 0) {
            return 0;
        }

        return (
                first * 100.0
                        + second * 75.0
                        + third * 50.0
                        + fourth * 25.0
        ) / totalPlaces;
    }
}

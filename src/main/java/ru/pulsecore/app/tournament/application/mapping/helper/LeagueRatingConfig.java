
package ru.pulsecore.app.tournament.application.mapping.helper;

import java.util.Locale;
import java.util.Map;

public final class LeagueRatingConfig {

    private static final Map<String, Double> ADJUSTMENTS = Map.of(
            "SUPER_LEAGUE", -0.484,
            "A", 0.000,
            "B", 0.526,
            "C", 0.805,
            "D", 1.567
    );

    private LeagueRatingConfig() {
    }

    public static double adjustmentFor(String league) {
        if (league == null || league.isBlank()) {
            return 0.0;
        }

        return ADJUSTMENTS.getOrDefault(
                league.trim().toUpperCase(Locale.ROOT),
                0.0
        );
    }
}

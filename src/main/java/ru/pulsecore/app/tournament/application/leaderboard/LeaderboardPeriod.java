package ru.pulsecore.app.tournament.application.leaderboard;

import java.time.LocalDate;

public record LeaderboardPeriod(String code, LocalDate start, LocalDate end) {

    public static final String WEEK = "WEEK";
    public static final String CUSTOM = "CUSTOM";

    public static LeaderboardPeriod preset(String code, LocalDate start, LocalDate end) {
        return new LeaderboardPeriod(code == null ? WEEK : code.toUpperCase(), start, end);
    }

    public static LeaderboardPeriod custom(LocalDate start, LocalDate end) {
        return new LeaderboardPeriod(CUSTOM, start, end);
    }

    public boolean isCustom() {
        return CUSTOM.equals(code);
    }
}
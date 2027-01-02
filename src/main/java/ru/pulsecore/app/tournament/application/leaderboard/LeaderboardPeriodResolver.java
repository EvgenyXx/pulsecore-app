package ru.pulsecore.app.tournament.application.leaderboard;

import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalDate;

@Component
public class LeaderboardPeriodResolver {

    private static final String PERIOD_WEEK = "WEEK";
    private static final String PERIOD_MONTH = "MONTH";
    private static final String PERIOD_YEAR = "YEAR";
    private static final String PERIOD_CUSTOM = "CUSTOM";

    private static final DayOfWeek DEFAULT_START_DAY = DayOfWeek.MONDAY;

    public LeaderboardPeriod resolvePeriod(String period, LocalDate start, LocalDate end) {
        String code = normalizePeriod(period);

        if (PERIOD_CUSTOM.equals(code)) {
            return LeaderboardPeriod.custom(start, end);
        }

        LocalDate now = LocalDate.now();
        LocalDate startDate = resolveStartDate(code, now);

        return LeaderboardPeriod.preset(code, startDate, now);
    }

    private String normalizePeriod(String period) {
        if (period == null) {
            return PERIOD_WEEK;
        }

        return period.toUpperCase();
    }

    private LocalDate resolveStartDate(String code, LocalDate now) {
        return switch (code) {
            case PERIOD_MONTH -> now.withDayOfMonth(1);
            case PERIOD_YEAR -> now.withDayOfYear(1);
            default -> now.with(DEFAULT_START_DAY);
        };
    }
}
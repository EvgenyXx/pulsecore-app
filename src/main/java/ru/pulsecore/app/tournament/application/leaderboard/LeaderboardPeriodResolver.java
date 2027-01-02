package ru.pulsecore.app.tournament.application.leaderboard;

import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalDate;

@Component
public class LeaderboardPeriodResolver {

    private static final String PERIOD_WEEK = "WEEK";
    private static final String PERIOD_MONTH = "MONTH";
    private static final String PERIOD_YEAR = "YEAR";
    private static final DayOfWeek DEFAULT_START_DAY = DayOfWeek.MONDAY;

    public LeaderboardPeriod resolvePeriod(String period, LocalDate start, LocalDate end) {
        if (isCustomRange(start, end)) {
            validateRange(start, end);
            return LeaderboardPeriod.custom(start, end);
        }

        LocalDate now = LocalDate.now();
        String code = normalizePeriod(period);
        LocalDate startDate = resolveStartDate(code, now);

        return LeaderboardPeriod.preset(code, startDate, now);
    }

    private boolean isCustomRange(LocalDate start, LocalDate end) {
        return start != null && end != null;
    }

    private void validateRange(LocalDate start, LocalDate end) {
        if (start.isAfter(end)) {
            throw new IllegalArgumentException("start must be <= end");
        }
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
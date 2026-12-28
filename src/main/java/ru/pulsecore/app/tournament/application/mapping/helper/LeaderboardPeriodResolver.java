package ru.pulsecore.app.tournament.application.mapping.helper;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalDate;

@Slf4j
@Component
public class LeaderboardPeriodResolver {

    public LocalDate resolveStart(String period, LocalDate now) {
        String p = period == null ? "" : period.toUpperCase();
        return switch (p) {
            case "MONTH" -> now.withDayOfMonth(1);
            case "YEAR" -> now.withDayOfYear(1);
            case "WEEK" -> now.with(DayOfWeek.MONDAY);
            default -> {
                log.warn("Неизвестный период '{}', используется WEEK", period);
                yield now.with(DayOfWeek.MONDAY);
            }
        };
    }
}
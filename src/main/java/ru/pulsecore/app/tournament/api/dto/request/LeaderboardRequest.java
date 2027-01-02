package ru.pulsecore.app.tournament.api.dto.request;

import jakarta.validation.constraints.AssertTrue;
import org.springframework.format.annotation.DateTimeFormat;
import ru.pulsecore.app.shared.enums.City;

import java.time.LocalDate;

public record LeaderboardRequest(
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end,
        City city
) {
    @AssertTrue(message = "start must be <= end")
    public boolean isRangeValid() {
        if (start == null || end == null) {
            return true;
        }
        return !start.isAfter(end);
    }
}
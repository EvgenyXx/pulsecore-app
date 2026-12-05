package ru.pulsecore.app.player.api.dto.request;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record UpdateEarningsStartDateRequest(
        @NotNull LocalDate startDate
) {}
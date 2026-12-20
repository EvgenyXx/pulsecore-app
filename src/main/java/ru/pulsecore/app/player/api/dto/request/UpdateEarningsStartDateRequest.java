package ru.pulsecore.app.player.api.dto.request;


import java.time.LocalDate;

public record UpdateEarningsStartDateRequest(
         LocalDate startDate
) {}
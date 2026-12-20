package ru.pulsecore.app.admin.api.dto;

import ru.pulsecore.app.shared.enums.City;

import java.time.LocalDate;

public record UpdatePlayerRequest(
        String name,
        String email,
        String primaryLeague,
        Boolean pushEnabled,
        Boolean notificationsEnabled,
        String selectedHalls,
        String liveSelectedHalls,
        City city,
        LocalDate earningsStartDate
) {}
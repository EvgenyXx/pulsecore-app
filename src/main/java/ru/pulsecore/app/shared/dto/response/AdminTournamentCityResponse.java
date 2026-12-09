package ru.pulsecore.app.shared.dto.response;

import ru.pulsecore.app.shared.enums.City;

import java.util.List;

public record AdminTournamentCityResponse(
        City city,
        List<AdminTournamentResponse> tournaments
) {
}

package ru.pulsecore.app.player.api.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.io.Serializable;

public record DetailPeriod(
        Double totalAmount,
        Double averageAmount,
        Long tournaments,
        Long matchesCount,
        Long wins,
        Long loses,
        Integer winrate,
        Long firstPlaces,
        Long secondPlaces,
        Long thirdPlaces,
        Long fourthPlaces,
        @JsonIgnore Double leagueAdjustedPlaceScore
) implements Serializable {

    public DetailPeriod(
            Double totalAmount,
            Double averageAmount,
            Long tournaments,
            Long matchesCount,
            Long wins,
            Long loses,
            Integer winrate,
            Long firstPlaces,
            Long secondPlaces,
            Long thirdPlaces,
            Long fourthPlaces
    ) {
        this(
                totalAmount,
                averageAmount,
                tournaments,
                matchesCount,
                wins,
                loses,
                winrate,
                firstPlaces,
                secondPlaces,
                thirdPlaces,
                fourthPlaces,
                null
        );
    }
}

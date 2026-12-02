
package ru.pulsecore.app.tournament.infrastructure.repository.projection;

import java.util.UUID;

public interface PlayerLeaguePlaceStatsProjection {

    UUID getPlayerId();

    String getLeague();

    Long getFirstPlaces();

    Long getSecondPlaces();

    Long getThirdPlaces();

    Long getFourthPlaces();
}

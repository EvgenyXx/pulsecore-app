
package ru.pulsecore.app.player.infrastructure.repository.projection;

import ru.pulsecore.app.shared.enums.City;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public interface PlayerDataProjection {
    UUID getId();
    String getName();
    String getEmail();
    String getPrimaryLeague();
    boolean getPushEnabled();
    boolean getNotificationsEnabled();
    boolean getHasActiveSubscription();
    String getSelectedHalls();
    String getLiveSelectedHalls();
    LocalDateTime getLastLoginAt();
    City getCity();
    LocalDate getEarningsStartDate();
    LocalDate getLeaderboardPeriodStart();
    LocalDate getLeaderboardPeriodEnd();
}

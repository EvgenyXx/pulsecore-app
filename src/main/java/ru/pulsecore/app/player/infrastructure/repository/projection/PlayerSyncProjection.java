package ru.pulsecore.app.player.infrastructure.repository.projection;

import java.util.UUID;

public interface PlayerSyncProjection {
    UUID getId();
    String getName();
}
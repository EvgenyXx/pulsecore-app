package ru.pulsecore.app.player.infrastructure.config;

import ru.pulsecore.app.player.domain.Player;

public interface PlayerSecurityUserFactory {

    PlayerSecurityUser create(Player player);
}
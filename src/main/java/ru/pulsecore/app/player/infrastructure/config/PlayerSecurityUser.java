package ru.pulsecore.app.player.infrastructure.config;

import org.springframework.security.core.userdetails.UserDetails;

public interface PlayerSecurityUser extends UserDetails {

    String getPlayerId();

    String getPlayerName();

    String getEmail();

    boolean isAdmin();
}
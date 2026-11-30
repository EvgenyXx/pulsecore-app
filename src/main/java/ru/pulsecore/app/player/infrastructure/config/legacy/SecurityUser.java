package ru.pulsecore.app.player.infrastructure.config.legacy;

import lombok.Getter;
import org.springframework.context.annotation.Profile;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import ru.pulsecore.app.player.domain.Player;
import ru.pulsecore.app.player.infrastructure.config.PlayerSecurityUser;

@Getter
@Profile("security-legacy")
public class SecurityUser extends User implements PlayerSecurityUser {

    private final String playerId;
    private final String playerName;
    private final String email;
    private final boolean isAdmin;

    public SecurityUser(Player player) {
        super(
                player.getEmail() != null ? player.getEmail() : player.getName(),
                player.getPassword(),
                !player.isBlocked(),
                true, true, true,
                player.getRoles().stream()
                        .map(role -> new SimpleGrantedAuthority(role.getName()))
                        .toList()
        );
        this.playerId = player.getId().toString();
        this.playerName = player.getName();
        this.email = player.getEmail();
        this.isAdmin = player.isAdmin();
    }
}
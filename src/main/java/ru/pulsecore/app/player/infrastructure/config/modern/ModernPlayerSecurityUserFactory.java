package ru.pulsecore.app.player.infrastructure.config.modern;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import ru.pulsecore.app.player.domain.Player;
import ru.pulsecore.app.player.infrastructure.config.PlayerSecurityUser;
import ru.pulsecore.app.player.infrastructure.config.PlayerSecurityUserFactory;

@Component
@Profile("security-modern")
public class ModernPlayerSecurityUserFactory implements PlayerSecurityUserFactory {

    @Override
    public PlayerSecurityUser create(Player player) {
        return new ModernSecurityUser(player);
    }
}
package ru.pulsecore.app.player.infrastructure.config.modern;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.pulsecore.app.player.application.player.PlayerSearchService;
import ru.pulsecore.app.player.domain.Player;
import java.util.UUID;


@Component
@RequiredArgsConstructor
@Profile("security-modern")
public class ModernUserDetailsService implements UserDetailsService {

    private final PlayerSearchService playerSearchService;

    @Override
    @Transactional
    public UserDetails loadUserByUsername(String playerId) throws UsernameNotFoundException {
        Player player = playerSearchService.getById(UUID.fromString(playerId));
        return new ModernSecurityUser(player);
    }
}
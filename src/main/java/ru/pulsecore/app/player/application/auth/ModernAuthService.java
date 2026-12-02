
package ru.pulsecore.app.player.application.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.rememberme.TokenBasedRememberMeServices;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.pulsecore.app.player.api.dto.response.AuthResponse;
import ru.pulsecore.app.player.api.dto.response.MeResponse;
import ru.pulsecore.app.player.application.mapper.PlayerMapper;
import ru.pulsecore.app.player.application.player.PlayerSearchService;
import ru.pulsecore.app.player.application.profile.ThemeService;
import ru.pulsecore.app.player.domain.Player;
import ru.pulsecore.app.player.infrastructure.repository.PlayerRepository;
import java.time.LocalDateTime;
import java.util.UUID;



@Service
@Profile("security-modern")
@RequiredArgsConstructor
public class ModernAuthService {

    private final PlayerAuthenticationService authenticationService;
    private final PlayerSearchService playerSearchService;
    private final PlayerMapper playerMapper;
    private final ThemeService themeService;
    private final PlayerRepository playerRepository;
    private final TokenBasedRememberMeServices rememberMeServices;
    private final UserDetailsService userDetailsService;

    public AuthResponse login(
            String email,
            String rawPassword,
            HttpServletRequest request,
            HttpSession session,
            HttpServletResponse response) {

        Player player = authenticationService.authenticate(email, rawPassword);
        AuthResponse authResponse = playerMapper.toAuthResponse(player);

        UserDetails userDetails =
                userDetailsService.loadUserByUsername(player.getId().toString());

        UsernamePasswordAuthenticationToken authToken =
                new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities());

        SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
        securityContext.setAuthentication(authToken);
        SecurityContextHolder.setContext(securityContext);

        session.setAttribute(
                HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                securityContext);

        rememberMeServices.loginSuccess(request, response, authToken);

        return authResponse;
    }

    @Transactional
    public MeResponse me(
            String playerId,
            HttpServletRequest request,
            HttpServletResponse response) {

        UUID id = UUID.fromString(playerId);
        Player player = playerSearchService.getById(id);

        player.setLastLoginAt(LocalDateTime.now());
        playerRepository.save(player);

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null
                && authentication.isAuthenticated()
                && authentication.getPrincipal() instanceof UserDetails) {

            rememberMeServices.loginSuccess(request, response, authentication);
        }

        String theme = themeService.getTheme(id);

        return new MeResponse(
                playerId,
                player.getName(),
                player.getEmail(),
                player.getCreatedAt(),
                player.isAdmin(),
                theme,
                player.getCity().name());
    }

    public void logout(
            HttpServletRequest request,
            HttpServletResponse response,
            HttpSession session) {

        rememberMeServices.logout(
                request,
                response,
                SecurityContextHolder.getContext().getAuthentication());

        if (session != null) {
            session.invalidate();
        }

        SecurityContextHolder.clearContext();
    }
}


package ru.pulsecore.app.player.infrastructure.config.modern;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.rememberme.TokenBasedRememberMeServices;
import ru.pulsecore.app.player.infrastructure.config.legacy.CustomLogoutSuccessHandler;
import ru.pulsecore.app.player.infrastructure.properties.SecurityProperties;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
@EnableMethodSecurity
@Profile("security-modern")
public class ModernSecurityConfig {

    private final CustomLogoutSuccessHandler logoutSuccessHandler;
    private final SecurityProperties securityProperties;
    private final TokenBasedRememberMeServices rememberMeServices;


    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .securityContext(securityContext -> securityContext
                        .requireExplicitSave(false))
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                        .maximumSessions(securityProperties.maximumSessions())
                        .maxSessionsPreventsLogin(false))
                .authorizeHttpRequests(auth -> {
                    auth.requestMatchers("/api/player/register")
                            .hasAuthority(securityProperties.adminAuthority());

                    auth.requestMatchers(HttpMethod.POST, "/api/player/oauth-finish")
                            .hasAuthority(securityProperties.adminAuthority());

                    securityProperties.publicUrls().forEach(url ->
                            auth.requestMatchers(url).permitAll());

                    securityProperties.authenticatedUrls().forEach(url ->
                            auth.requestMatchers(url).authenticated());

                    securityProperties.adminUrls().forEach(url ->
                            auth.requestMatchers(url).hasAuthority(securityProperties.adminAuthority()));

                    auth.anyRequest().authenticated();
                })
                .formLogin(AbstractHttpConfigurer::disable)
                .rememberMe(rememberMe -> rememberMe
                        .rememberMeServices(rememberMeServices))
                .logout(logout -> logout
                        .logoutUrl(securityProperties.logoutUrl())
                        .logoutSuccessHandler(logoutSuccessHandler)
                        .invalidateHttpSession(true)
                        .deleteCookies(securityProperties.sessionCookieName()))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) -> {
                            if (request.getRequestURI().startsWith(securityProperties.apiPathPrefix())) {
                                response.sendError(
                                        securityProperties.apiErrorStatus(),
                                        securityProperties.apiErrorMessage());
                            } else {
                                response.sendRedirect(securityProperties.loginPage());
                            }
                        }));

        return http.build();
    }
}
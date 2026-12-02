
package ru.pulsecore.app.player.infrastructure.config.modern;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.rememberme.TokenBasedRememberMeServices;

@Configuration
@RequiredArgsConstructor
public class RememberMeConfig {

    @Bean
    public TokenBasedRememberMeServices rememberMeServices(
            @Value("${app.security.remember-me.key}") String key,
            UserDetailsService userDetailsService,
            @Value("${app.security.remember-me.cookie-name:remember-me}") String cookieName,
            @Value("${app.security.remember-me.token-validity-seconds:2592000}") int validitySeconds,
            @Value("${app.security.remember-me.secure-cookie:true}") boolean secureCookie) {

        TokenBasedRememberMeServices services =
                new TokenBasedRememberMeServices(key, userDetailsService);

        services.setCookieName(cookieName);
        services.setTokenValiditySeconds(validitySeconds);
        services.setUseSecureCookie(secureCookie);
        services.setAlwaysRemember(true);

        return services;
    }
}

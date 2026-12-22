package com.skillwallet.config;

import com.skillwallet.service.AppUserService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

@Configuration
public class SecurityConfig {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http, AppUserService users)
            throws Exception {

        OidcUserService delegate = new OidcUserService();

        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/", "/index.html", "/css/**",
                    "/js/**", "/api/auth/**", "/error"
                ).permitAll()
                .anyRequest().permitAll()
            )
            .csrf(csrf -> csrf.disable())
            .oauth2Login(oauth -> oauth
                .userInfoEndpoint(info -> info.oidcUserService(
                    (OidcUserRequest request) -> {
                        OidcUser user = delegate.loadUser(request);

                        users.upsertGoogleUser(
                            user.getAttribute("name"),
                            user.getAttribute("email"),
                            user.getAttribute("picture")
                        );

                        return user;
                    }
                ))
                .defaultSuccessUrl("/index.html", true)
            )
            .logout(logout -> logout.logoutSuccessUrl("/index.html"));

        return http.build();
    }
}
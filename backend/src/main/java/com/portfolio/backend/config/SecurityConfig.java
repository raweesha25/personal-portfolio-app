package com.portfolio.backend.config;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Value("${app.frontend.url}")
    private String frontendUrl;

    @Value("${app.security.dev-open-admin:false}")
    private boolean devOpenAdmin;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${spring.security.oauth2.client.registration.google.client-id:}")
    private String googleClientId;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> {})
            .csrf(csrf -> csrf.disable())
            .exceptionHandling(exceptions ->
                exceptions.defaultAuthenticationEntryPointFor(
                    new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                    request -> request.getRequestURI().startsWith("/api/admin/")
                )
            )
            .authorizeHttpRequests(auth -> {
                auth.requestMatchers(HttpMethod.GET, "/api/health").permitAll();
                auth.requestMatchers("/", "/error", "/login/**", "/oauth2/**").permitAll();
                auth.requestMatchers(HttpMethod.GET, "/api/admin/session").permitAll();

                if (devOpenAdmin) {
                    auth.requestMatchers("/api/admin/profiles/**").permitAll();
                    auth.requestMatchers("/api/admin/projects/**").permitAll();
                    auth.requestMatchers("/api/admin/skills/**").permitAll();
                    auth.requestMatchers("/api/admin/certificates/**").permitAll();
                    auth.requestMatchers("/api/admin/contact-messages/**").permitAll();
                }

                auth.requestMatchers("/api/admin/**").authenticated();
                auth.anyRequest().permitAll();
            });

        if (isGoogleOAuthConfigured()) {
            http
                .oauth2Login(oauth2 -> oauth2
                    .successHandler((request, response, authentication) -> {
                        if (!isAuthorizedAdmin(authentication)) {
                            new SecurityContextLogoutHandler().logout(request, response, authentication);
                            response.sendRedirect(frontendUrl + "/admin-login?error=unauthorized");
                            return;
                        }

                        response.sendRedirect(frontendUrl + "/admin-dashboard?login=success");
                    })
                    .failureHandler((request, response, exception) ->
                        response.sendRedirect(frontendUrl + "/admin-login?error=oauth_failed")
                    )
                )
                .logout(logout -> logout.logoutSuccessHandler((request, response, authentication) ->
                    response.sendRedirect(frontendUrl + "/admin-login?logout=success")
                ));
        }

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of(frontendUrl));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    private boolean isAuthorizedAdmin(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof OAuth2User oAuth2User)) {
            return false;
        }

        Object emailAttribute = oAuth2User.getAttributes().get("email");
        if (emailAttribute == null) {
            return false;
        }

        return adminEmail.equalsIgnoreCase(emailAttribute.toString());
    }

    private boolean isGoogleOAuthConfigured() {
        return googleClientId != null && !googleClientId.isBlank();
    }
}

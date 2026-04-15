package com.portfolio.backend.controller;

import java.util.Map;

import com.portfolio.backend.dto.AdminSessionResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminSessionController {

    private final String adminEmail;
    private final boolean devOpenAdmin;
    private final String googleClientId;

    public AdminSessionController(
        @Value("${app.admin.email}") String adminEmail,
        @Value("${app.security.dev-open-admin:false}") boolean devOpenAdmin,
        @Value("${spring.security.oauth2.client.registration.google.client-id:}") String googleClientId
    ) {
        this.adminEmail = adminEmail;
        this.devOpenAdmin = devOpenAdmin;
        this.googleClientId = googleClientId;
    }

    @GetMapping("/session")
    public AdminSessionResponse getAdminSession(Authentication authentication) {
        boolean oauthConfigured = isGoogleOAuthConfigured();

        if (
            authentication == null ||
            !authentication.isAuthenticated() ||
            authentication instanceof AnonymousAuthenticationToken
        ) {
            return new AdminSessionResponse(false, devOpenAdmin, devOpenAdmin, oauthConfigured, "", "");
        }

        String name = authentication.getName();
        String email = "";

        if (authentication.getPrincipal() instanceof OAuth2User oAuth2User) {
            Map<String, Object> attributes = oAuth2User.getAttributes();
            name = stringValue(attributes.getOrDefault("name", name));
            email = stringValue(attributes.get("email"));
        }

        boolean admin = devOpenAdmin || adminEmail.equalsIgnoreCase(email);

        return new AdminSessionResponse(true, admin, devOpenAdmin, oauthConfigured, name, email);
    }

    private String stringValue(Object value) {
        return value == null ? "" : value.toString();
    }

    private boolean isGoogleOAuthConfigured() {
        return googleClientId != null && !googleClientId.isBlank();
    }
}

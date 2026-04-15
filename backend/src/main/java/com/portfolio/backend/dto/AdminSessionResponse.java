package com.portfolio.backend.dto;

public record AdminSessionResponse(
    boolean authenticated,
    boolean admin,
    boolean devMode,
    boolean oauthConfigured,
    String name,
    String email
) {
}

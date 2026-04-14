package com.portfolio.backend.dto;

public record ProfileResponse(
    String id,
    String fullName,
    String headline,
    String bio,
    String email,
    String location
) {
}

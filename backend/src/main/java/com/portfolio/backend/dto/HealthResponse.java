package com.portfolio.backend.dto;

import java.time.Instant;

public record HealthResponse(
    String status,
    String application,
    Instant timestamp
) {
}

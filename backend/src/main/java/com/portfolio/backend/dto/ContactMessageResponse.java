package com.portfolio.backend.dto;

import java.time.Instant;

public record ContactMessageResponse(
    String id,
    String name,
    String email,
    String message,
    Instant submittedAt,
    boolean read
) {
}

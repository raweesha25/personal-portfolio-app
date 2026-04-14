package com.portfolio.backend.dto;

import java.time.LocalDate;

public record CertificateResponse(
    String id,
    String title,
    String issuer,
    LocalDate issueDate,
    String credentialUrl
) {
}

package com.portfolio.backend.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CertificateRequest(
    @NotBlank(message = "Certificate title is required")
    @Size(max = 150, message = "Certificate title must not exceed 150 characters")
    String title,

    @NotBlank(message = "Issuer is required")
    @Size(max = 120, message = "Issuer must not exceed 120 characters")
    String issuer,

    @NotNull(message = "Issue date is required")
    LocalDate issueDate,

    @Size(max = 255, message = "Credential URL must not exceed 255 characters")
    String credentialUrl
) {
}

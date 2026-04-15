package com.portfolio.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProfileRequest(
    @NotBlank(message = "Full name is required")
    @Size(max = 120, message = "Full name must not exceed 120 characters")
    String fullName,

    @NotBlank(message = "Headline is required")
    @Size(max = 180, message = "Headline must not exceed 180 characters")
    String headline,

    @NotBlank(message = "Bio is required")
    @Size(max = 2000, message = "Bio must not exceed 2000 characters")
    String bio,

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Size(max = 150, message = "Email must not exceed 150 characters")
    String email,

    @Size(max = 40, message = "Phone number must not exceed 40 characters")
    String phoneNumber,

    @NotBlank(message = "Location is required")
    @Size(max = 120, message = "Location must not exceed 120 characters")
    String location,

    @Size(max = 250, message = "GitHub URL must not exceed 250 characters")
    String githubUrl,

    @Size(max = 250, message = "LinkedIn URL must not exceed 250 characters")
    String linkedInUrl
) {
}

package com.portfolio.backend.dto;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

public record ProjectRequest(
    @NotBlank(message = "Title is required")
    @Size(max = 120, message = "Title must not exceed 120 characters")
    String title,

    @NotBlank(message = "Description is required")
    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    String description,

    @NotEmpty(message = "At least one technology is required")
    List<@NotBlank(message = "Technology name must not be blank") String> technologies,

    @Size(max = 255, message = "GitHub URL must not exceed 255 characters")
    String githubUrl,

    @Size(max = 255, message = "Live demo URL must not exceed 255 characters")
    String liveDemoUrl,

    boolean featured
) {
}

package com.portfolio.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SkillRequest(
    @NotBlank(message = "Skill name is required")
    @Size(max = 100, message = "Skill name must not exceed 100 characters")
    String name,

    @NotBlank(message = "Skill category is required")
    @Size(max = 80, message = "Skill category must not exceed 80 characters")
    String category,

    @NotBlank(message = "Skill level is required")
    @Size(max = 50, message = "Skill level must not exceed 50 characters")
    String level
) {
}

package com.portfolio.backend.dto;

import java.util.List;

public record ProjectResponse(
    String id,
    String title,
    String description,
    List<String> technologies,
    String githubUrl,
    String liveDemoUrl,
    boolean featured
) {
}

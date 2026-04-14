package com.portfolio.backend.service;

import java.time.Instant;

import com.portfolio.backend.dto.HealthResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class HealthService {

    @Value("${spring.application.name}")
    private String applicationName;

    public HealthResponse getHealthStatus() {
        return new HealthResponse("UP", applicationName, Instant.now());
    }
}

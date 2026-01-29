package com.connectifyapp.connectifyapp_backend.controller;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/health")
@Tag(name = "Health", description = "Health check endpoints")
public class HealthController {

    @GetMapping
    @Operation(summary = "Check API health status")
    public Map<String, String> healthCheck() {
        return Map.of(
                "status", "UP",
                "service", "Digital Business Cards API",
                "timestamp", java.time.LocalDateTime.now().toString()
        );
    }
}

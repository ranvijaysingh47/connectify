package com.connectifyapp.connectifyapp_backend.controller;

import com.connectifyapp.connectifyapp_backend.service.GeminiAIService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/ai")
@Tag(name = "AI Services", description = "AI-powered features endpoints")
public class AIController {

    @Autowired
    private GeminiAIService geminiAIService;

    @PostMapping("/generate-description")
    @Operation(summary = "Generate professional description using AI")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> generateDescription(
            @RequestBody Map<String, String> request) {
        try {
            String name = request.get("name");
            String jobTitle = request.get("jobTitle");
            String company = request.get("company");
            String existingDescription = request.get("existingDescription");
            String profession = request.get("profession");

            if (name == null || jobTitle == null) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Name and job title are required"));
            }

            String generatedDescription = geminiAIService.generateProfileDescription(
                    name, jobTitle, company, existingDescription, profession);

            Map<String, Object> response = new HashMap<>();
            response.put("generatedDescription", generatedDescription);
            response.put("name", name);
            response.put("jobTitle", jobTitle);
            response.put("company", company);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Failed to generate description: " + e.getMessage()));
        }
    }

    @GetMapping("/theme-suggestion/{profession}")
    @Operation(summary = "Get profession-based theme suggestions")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> getThemeSuggestion(@PathVariable String profession) {
        try {
            String themeSuggestion = geminiAIService.generateProfessionBasedTheme(profession);

            Map<String, Object> response = new HashMap<>();
            response.put("profession", profession);
            response.put("themeSuggestion", themeSuggestion);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Failed to generate theme suggestion: " + e.getMessage()));
        }
    }
}


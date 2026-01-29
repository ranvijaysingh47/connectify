package com.connectifyapp.connectifyapp_backend.controller;

import com.connectifyapp.connectifyapp_backend.dto.DigitalCardDto;
import com.connectifyapp.connectifyapp_backend.service.DigitalCardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cards")
@Tag(name = "Digital Cards", description = "Digital Card management endpoints")
public class DigitalCardController {

    @Autowired
    private DigitalCardService digitalCardService;

    @PostMapping
    @Operation(summary = "Create a new digital card")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<DigitalCardDto> createCard(@Valid @RequestBody DigitalCardDto cardDto) {
        DigitalCardDto createdCard = digitalCardService.createCard(cardDto);
        return ResponseEntity.ok(createdCard);
    }

    @PutMapping("/{cardId}")
    @Operation(summary = "Update a digital card")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<DigitalCardDto> updateCard(
            @PathVariable Long cardId,
            @Valid @RequestBody DigitalCardDto cardDto) {
        DigitalCardDto updatedCard = digitalCardService.updateCard(cardId, cardDto);
        return ResponseEntity.ok(updatedCard);
    }

    @GetMapping
    @Operation(summary = "Get all cards for current user")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<DigitalCardDto>> getUserCards() {
        List<DigitalCardDto> cards = digitalCardService.getUserCards();
        return ResponseEntity.ok(cards);
    }

    @GetMapping("/{cardId}")
    @Operation(summary = "Get a specific card by ID")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<DigitalCardDto> getCard(@PathVariable Long cardId) {
        DigitalCardDto card = digitalCardService.getCardById(cardId);
        return ResponseEntity.ok(card);
    }

    @GetMapping("/public/{slug}")
    @Operation(summary = "Get a public card by slug")
    public ResponseEntity<DigitalCardDto> getPublicCard(@PathVariable String slug) {
        DigitalCardDto card = digitalCardService.getPublicCardBySlug(slug);
        return ResponseEntity.ok(card);
    }

    @DeleteMapping("/{cardId}")
    @Operation(summary = "Delete a digital card (soft delete)")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> deleteCard(@PathVariable Long cardId) {
        digitalCardService.deleteCard(cardId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{cardId}/generate-description")
    @Operation(summary = "Generate AI description for a card")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<DigitalCardDto> generateAIDescription(@PathVariable Long cardId) {
        DigitalCardDto updatedCard = digitalCardService.generateAIDescription(cardId);
        return ResponseEntity.ok(updatedCard);
    }
}


package com.connectifyapp.connectifyapp_backend.controller;

import com.connectifyapp.connectifyapp_backend.service.AudioService;
import com.connectifyapp.connectifyapp_backend.service.AudioStreamingService;
import com.connectifyapp.connectifyapp_backend.service.DigitalCardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/audio")
@Tag(name = "Audio", description = "Audio recording management and streaming endpoints")
public class AudioController {

    @Autowired
    private AudioService audioService;

    @Autowired
    private AudioStreamingService audioStreamingService;

    @Autowired
    private DigitalCardService digitalCardService;

    @PostMapping("/card/{cardId}/upload")
    @Operation(summary = "Upload audio intro for a digital card")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> uploadAudioIntro(
            @PathVariable Long cardId,
            @RequestParam("file") MultipartFile file) {
        try {
            String audioUrl = audioService.uploadAudioIntro(cardId, file);

            Map<String, Object> response = new HashMap<>();
            response.put("message", "Audio uploaded successfully");
            response.put("audioUrl", audioUrl);
            response.put("cardId", cardId);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to upload audio: " + e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    @DeleteMapping("/card/{cardId}")
    @Operation(summary = "Delete audio intro from a digital card")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> deleteAudioIntro(@PathVariable Long cardId) {
        try {
            audioService.deleteAudioIntro(cardId);

            Map<String, Object> response = new HashMap<>();
            response.put("message", "Audio deleted successfully");
            response.put("cardId", cardId);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to delete audio: " + e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    @GetMapping("/stream/{fileName:.+}")
    @Operation(summary = "Stream audio file with byte-range support")
    public ResponseEntity<Resource> streamAudio(
            @PathVariable String fileName,
            @RequestHeader(value = "Range", required = false) String rangeHeader) {
        return audioStreamingService.streamAudio(fileName, rangeHeader);
    }

    @GetMapping("/metadata/{fileName:.+}")
    @Operation(summary = "Get audio file metadata")
    public ResponseEntity<?> getAudioMetadata(@PathVariable String fileName) {
        return audioStreamingService.getAudioMetadata(fileName);
    }

    @GetMapping("/card/{cardId}")
    @Operation(summary = "Get audio information for a digital card")
    public ResponseEntity<?> getCardAudioInfo(@PathVariable Long cardId) {
        try {
            var cardDto = digitalCardService.getCardById(cardId);

            Map<String, Object> response = new HashMap<>();
            response.put("cardId", cardId);
            response.put("hasAudio", cardDto.getAudioIntroUrl() != null);
            response.put("audioUrl", cardDto.getAudioIntroUrl());

            if (cardDto.getAudioIntroUrl() != null) {
                String fileName = cardDto.getAudioIntroUrl();
                if (fileName.contains("/")) {
                    fileName = fileName.substring(fileName.lastIndexOf("/") + 1);
                }

                String streamUrl = "/api/audio/stream/" + fileName;
                response.put("streamUrl", streamUrl);
                response.put("metadataUrl", "/api/audio/metadata/" + fileName);
            }

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to get audio info: " + e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    @GetMapping("/health")
    @Operation(summary = "Audio service health check")
    public ResponseEntity<?> healthCheck() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "healthy");
        response.put("service", "audio-streaming");
        response.put("features", new String[] {
                "byte-range-requests",
                "play-pause-support",
                "seek-support",
                "multiple-formats"
        });
        return ResponseEntity.ok(response);
    }
}


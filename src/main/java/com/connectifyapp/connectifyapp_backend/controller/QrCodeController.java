package com.connectifyapp.connectifyapp_backend.controller;

import com.connectifyapp.connectifyapp_backend.service.EnhancedQrCodeService;
import com.connectifyapp.connectifyapp_backend.service.DigitalCardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/qr-code")
@Tag(name = "QR Code", description = "QR Code generation and management endpoints")
public class QrCodeController {

    @Autowired
    private EnhancedQrCodeService qrCodeService;

    @Autowired
    private DigitalCardService digitalCardService;

    @GetMapping("/card/{cardId}")
    @Operation(summary = "Get QR code for a specific card (base64)")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> getQRCodeForCard(@PathVariable Long cardId) {
        try {
            String qrCodeBase64 = qrCodeService.getOrGenerateQRCode(cardId);

            Map<String, Object> response = new HashMap<>();
            response.put("cardId", cardId);
            response.put("qrCode", qrCodeBase64);
            response.put("type", "base64");

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to generate QR code: " + e.getMessage()));
        }
    }

    @GetMapping("/card/{cardId}/download")
    @Operation(summary = "Download QR code as PNG image")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<byte[]> downloadQRCode(@PathVariable Long cardId) {
        try {
            var cardDto = digitalCardService.getCardById(cardId);
            String cardUrl = "http://localhost:4200/card-view/" + cardDto.getId();

            byte[] qrCodeBytes = qrCodeService.generateQRCodeBytes(cardUrl, 400, 400);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.IMAGE_PNG);
            headers.setContentDispositionFormData("attachment",
                    "qr-code-" + cardDto.getUniqueSlug() + ".png");

            return new ResponseEntity<>(qrCodeBytes, headers, HttpStatus.OK);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/generate")
    @Operation(summary = "Generate QR code for any text/URL")
    public ResponseEntity<?> generateQRCode(
            @RequestParam String text,
            @RequestParam(defaultValue = "300") int width,
            @RequestParam(defaultValue = "300") int height) {
        try {
            String qrCodeBase64 = qrCodeService.generateQRCodeImage(text, width, height);

            Map<String, Object> response = new HashMap<>();
            response.put("text", text);
            response.put("qrCode", qrCodeBase64);
            response.put("dimensions", width + "x" + height);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Failed to generate QR code: " + e.getMessage()));
        }
    }
}


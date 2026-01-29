package com.connectifyapp.connectifyapp_backend.service;

import com.connectifyapp.connectifyapp_backend.model.DigitalCard;
import com.connectifyapp.connectifyapp_backend.repository.DigitalCardRepository;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;

@Service
public class EnhancedQrCodeService {

    @Value("${app.base-url}")
    private String baseUrl;

    @Autowired
    private DigitalCardRepository digitalCardRepository;

    public String generateQRCodeImage(String text, int width, int height) throws WriterException, IOException {
        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrCodeWriter.encode(text, BarcodeFormat.QR_CODE, width, height);

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        MatrixToImageWriter.writeToStream(bitMatrix, "PNG", outputStream);

        byte[] qrCodeBytes = outputStream.toByteArray();
        return "data:image/png;base64," + Base64.getEncoder().encodeToString(qrCodeBytes);
    }

    public String generateAndSaveQRCodeForCard(DigitalCard card) {
        try {
            String cardUrl = baseUrl + "/cards/public/" + card.getUniqueSlug();
            String qrCodeBase64 = generateQRCodeImage(cardUrl, 300, 300);

            card.setQrCodeUrl(qrCodeBase64);
            digitalCardRepository.save(card);

            return qrCodeBase64;
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate QR code for card: " + e.getMessage());
        }
    }

    public String getOrGenerateQRCode(Long cardId) {
        DigitalCard card = digitalCardRepository.findById(cardId)
                .orElseThrow(() -> new RuntimeException("Card not found"));

        if (card.getQrCodeUrl() != null && !card.getQrCodeUrl().isEmpty()) {
            return card.getQrCodeUrl();
        }

        return generateAndSaveQRCodeForCard(card);
    }

    public byte[] generateQRCodeBytes(String text, int width, int height) throws WriterException, IOException {
        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrCodeWriter.encode(text, BarcodeFormat.QR_CODE, width, height);

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        MatrixToImageWriter.writeToStream(bitMatrix, "PNG", outputStream);

        return outputStream.toByteArray();
    }
}

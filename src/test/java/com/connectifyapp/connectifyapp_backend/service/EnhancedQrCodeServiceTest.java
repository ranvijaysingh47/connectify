package com.connectifyapp.connectifyapp_backend.service;

import com.connectifyapp.connectifyapp_backend.model.DigitalCard;
import com.connectifyapp.connectifyapp_backend.repository.DigitalCardRepository;
import com.google.zxing.WriterException;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class EnhancedQrCodeServiceTest {

    @Mock
    private DigitalCardRepository digitalCardRepository;

    @InjectMocks
    private EnhancedQrCodeService qrCodeService;

    @Test
    void generateAndSaveQRCodeForCard_generatesAndSaves() throws Exception {
        DigitalCard card = new DigitalCard();
        card.setId(1L);
        card.setUniqueSlug("slug-1");

        when(digitalCardRepository.save(any())).thenReturn(card);

        String base64 = qrCodeService.generateAndSaveQRCodeForCard(card);
        assertThat(base64).contains("data:image/png;base64,");
        verify(digitalCardRepository).save(card);
    }

    @Test
    void generateQRCodeImage_returnsBase64() throws WriterException, Exception {
        String img = qrCodeService.generateQRCodeImage("hello", 100, 100);
        assertThat(img).startsWith("data:image/png;base64,");
    }
}

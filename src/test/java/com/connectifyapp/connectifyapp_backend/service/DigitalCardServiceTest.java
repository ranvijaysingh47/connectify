package com.connectifyapp.connectifyapp_backend.service;

import com.connectifyapp.connectifyapp_backend.dto.DigitalCardDto;
import com.connectifyapp.connectifyapp_backend.model.DigitalCard;
import com.connectifyapp.connectifyapp_backend.model.User;
import com.connectifyapp.connectifyapp_backend.repository.DigitalCardRepository;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
public class DigitalCardServiceTest {

    @Mock
    private DigitalCardRepository digitalCardRepository;

    @Mock
    private AuthService authService;

    @Mock
    private EnhancedQrCodeService enhancedQrCodeService;

    @Mock
    private GeminiAIService geminiAIService;

    @InjectMocks
    private DigitalCardService digitalCardService;

    @Test
    void createCard_savesAndGeneratesQr() {
        User current = new User();
        current.setId(11L);
        when(authService.getCurrentUser()).thenReturn(current);

        DigitalCard saved = new DigitalCard();
        saved.setId(99L);
        saved.setName("Alice");
        when(digitalCardRepository.save(any(DigitalCard.class))).thenReturn(saved);

        DigitalCardDto dto = new DigitalCardDto();
        dto.setName("Alice");
        dto.setJobTitle("Engineer");
        dto.setEmail("a@example.com");

        var result = digitalCardService.createCard(dto);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(99L);
        verify(enhancedQrCodeService).generateAndSaveQRCodeForCard(saved);
    }
}

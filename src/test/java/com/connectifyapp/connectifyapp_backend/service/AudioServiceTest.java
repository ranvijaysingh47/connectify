package com.connectifyapp.connectifyapp_backend.service;

import com.connectifyapp.connectifyapp_backend.exception.BusinessException;
import com.connectifyapp.connectifyapp_backend.model.DigitalCard;
import com.connectifyapp.connectifyapp_backend.model.User;
import com.connectifyapp.connectifyapp_backend.repository.DigitalCardRepository;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
public class AudioServiceTest {

    @Mock
    private FileStorageService fileStorageService;

    @Mock
    private DigitalCardRepository digitalCardRepository;

    @Mock
    private AuthService authService;

    @InjectMocks
    private AudioService audioService;

    @Test
    void uploadAudioIntro_success_and_replacesOld() {
        Long cardId = 42L;
        User user = new User();
        user.setId(7L);

        DigitalCard card = new DigitalCard();
        card.setId(cardId);
        card.setUser(user);
        card.setAudioIntroUrl("audio/old.mp3");

        when(digitalCardRepository.findByIdAndIsActiveTrue(cardId)).thenReturn(Optional.of(card));
        when(authService.getCurrentUserId()).thenReturn(user.getId());
        when(fileStorageService.storeFile(any(), eq("audio"))).thenReturn("audio/new.mp3");
        when(fileStorageService.getFileUrl("audio/new.mp3")).thenReturn("/api/files/audio/new.mp3");

        MockMultipartFile upload = new MockMultipartFile("file", "intro.mp3", "audio/mpeg", "hi".getBytes());

        String url = audioService.uploadAudioIntro(cardId, upload);

        assertThat(url).isEqualTo("/api/files/audio/new.mp3");
        verify(fileStorageService).deleteFile("audio/old.mp3");
        verify(digitalCardRepository).save(any(DigitalCard.class));
    }

    @Test
    void uploadAudioIntro_unauthorizedUser_throws() {
        Long cardId = 1L;
        User owner = new User();
        owner.setId(9L);
        DigitalCard card = new DigitalCard();
        card.setId(cardId);
        card.setUser(owner);

        when(digitalCardRepository.findByIdAndIsActiveTrue(cardId)).thenReturn(Optional.of(card));
        when(authService.getCurrentUserId()).thenReturn(999L);

        MockMultipartFile upload = new MockMultipartFile("file", "intro.mp3", "audio/mpeg", "hi".getBytes());
        assertThatThrownBy(() -> audioService.uploadAudioIntro(cardId, upload))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    void uploadAudioIntro_invalidMime_throws() {
        Long cardId = 5L;
        User user = new User();
        user.setId(2L);
        DigitalCard card = new DigitalCard();
        card.setId(cardId);
        card.setUser(user);

        when(digitalCardRepository.findByIdAndIsActiveTrue(cardId)).thenReturn(Optional.of(card));
        when(authService.getCurrentUserId()).thenReturn(user.getId());

        MockMultipartFile upload = new MockMultipartFile("file", "file.txt", "text/plain", "x".getBytes());
        assertThatThrownBy(() -> audioService.uploadAudioIntro(cardId, upload))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Only audio files are allowed");
    }
}

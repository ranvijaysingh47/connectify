package com.connectifyapp.connectifyapp_backend.service;

import com.connectifyapp.connectifyapp_backend.exception.BusinessException;
import com.connectifyapp.connectifyapp_backend.exception.ResourceNotFoundException;
import com.connectifyapp.connectifyapp_backend.model.DigitalCard;
import com.connectifyapp.connectifyapp_backend.repository.DigitalCardRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class AudioService {

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private DigitalCardRepository digitalCardRepository;

    @Autowired
    private AuthService authService;

    public String uploadAudioIntro(Long cardId, MultipartFile audioFile) {
        DigitalCard card = digitalCardRepository.findByIdAndIsActiveTrue(cardId)
                .orElseThrow(() -> new ResourceNotFoundException("DigitalCard", "id", cardId));

        if (!card.getUser().getId().equals(authService.getCurrentUserId())) {
            throw new ResourceNotFoundException("DigitalCard", "id", cardId);
        }

        if (!audioFile.getContentType().startsWith("audio/")) {
            throw new BusinessException("Only audio files are allowed");
        }

        String fileName = fileStorageService.storeFile(audioFile, "audio");

        if (card.getAudioIntroUrl() != null) {
            try {
                fileStorageService.deleteFile(card.getAudioIntroUrl());
            } catch (Exception e) {
                System.err.println("Failed to delete old audio file: " + e.getMessage());
            }
        }

        card.setAudioIntroUrl(fileName);
        digitalCardRepository.save(card);

        return fileStorageService.getFileUrl(fileName);
    }

    public void deleteAudioIntro(Long cardId) {
        DigitalCard card = digitalCardRepository.findByIdAndIsActiveTrue(cardId)
                .orElseThrow(() -> new ResourceNotFoundException("DigitalCard", "id", cardId));

        if (!card.getUser().getId().equals(authService.getCurrentUserId())) {
            throw new ResourceNotFoundException("DigitalCard", "id", cardId);
        }

        if (card.getAudioIntroUrl() != null) {
            fileStorageService.deleteFile(card.getAudioIntroUrl());
            card.setAudioIntroUrl(null);
            digitalCardRepository.save(card);
        }
    }
}


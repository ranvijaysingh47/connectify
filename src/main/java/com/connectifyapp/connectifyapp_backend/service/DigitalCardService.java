package com.connectifyapp.connectifyapp_backend.service;

import com.connectifyapp.connectifyapp_backend.dto.DigitalCardDto;
import com.connectifyapp.connectifyapp_backend.exception.ResourceNotFoundException;
import com.connectifyapp.connectifyapp_backend.model.DigitalCard;
import com.connectifyapp.connectifyapp_backend.model.User;
import com.connectifyapp.connectifyapp_backend.repository.DigitalCardRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class DigitalCardService {

    @Autowired
    private DigitalCardRepository digitalCardRepository;

    @Autowired
    private AuthService authService;

    @Autowired
    private EnhancedQrCodeService enhancedQrCodeService;

    @Autowired
    private GeminiAIService geminiAIService;

    public DigitalCardDto createCard(DigitalCardDto cardDto) {
        User currentUser = authService.getCurrentUser();

        DigitalCard card = new DigitalCard();
        mapDtoToEntity(cardDto, card);
        card.setUser(currentUser);

        DigitalCard savedCard = digitalCardRepository.save(card);

        // Generate QR code after saving (needs ID for URL)
        enhancedQrCodeService.generateAndSaveQRCodeForCard(savedCard);

        return mapEntityToDto(savedCard);
    }

    public DigitalCardDto updateCard(Long cardId, DigitalCardDto cardDto) {
        DigitalCard card = digitalCardRepository.findByIdAndIsActiveTrue(cardId)
                .orElseThrow(() -> new ResourceNotFoundException("DigitalCard", "id", cardId));

        // Check if the card belongs to the current user
        if (!card.getUser().getId().equals(authService.getCurrentUserId())) {
            throw new ResourceNotFoundException("DigitalCard", "id", cardId);
        }

        mapDtoToEntity(cardDto, card);
        DigitalCard updatedCard = digitalCardRepository.save(card);
        return mapEntityToDto(updatedCard);
    }

    public List<DigitalCardDto> getUserCards() {
        Long userId = authService.getCurrentUserId();
        return digitalCardRepository.findActiveCardsByUserId(userId)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }

    public DigitalCardDto getCardById(Long cardId) {
        DigitalCard card = digitalCardRepository.findByIdAndIsActiveTrue(cardId)
                .orElseThrow(() -> new ResourceNotFoundException("DigitalCard", "id", cardId));

        // Check if the card belongs to the current user or is public
        if (!card.getUser().getId().equals(authService.getCurrentUserId()) && !card.getIsPublic()) {
            throw new ResourceNotFoundException("DigitalCard", "id", cardId);
        }

        return mapEntityToDto(card);
    }

    public DigitalCardDto getPublicCardBySlug(String slug) {
        DigitalCard card = digitalCardRepository.findByUniqueSlugAndIsActiveTrueAndIsPublicTrue(slug)
                .orElseThrow(() -> new ResourceNotFoundException("DigitalCard", "slug", slug));
        return mapEntityToDto(card);
    }

    public void deleteCard(Long cardId) {
        DigitalCard card = digitalCardRepository.findByIdAndIsActiveTrue(cardId)
                .orElseThrow(() -> new ResourceNotFoundException("DigitalCard", "id", cardId));

        if (!card.getUser().getId().equals(authService.getCurrentUserId())) {
            throw new ResourceNotFoundException("DigitalCard", "id", cardId);
        }

        card.setIsActive(false);
        digitalCardRepository.save(card);
    }

    public DigitalCardDto generateAIDescription(Long cardId) {
        DigitalCard card = digitalCardRepository.findByIdAndIsActiveTrue(cardId)
                .orElseThrow(() -> new ResourceNotFoundException("DigitalCard", "id", cardId));

        if (!card.getUser().getId().equals(authService.getCurrentUserId())) {
            throw new ResourceNotFoundException("DigitalCard", "id", cardId);
        }

        String generatedDescription = geminiAIService.generateProfileDescription(
                card.getName(),
                card.getJobTitle(),
                card.getCompany(),
                card.getDescription(),
                "Professional"
        );

        card.setDescription(generatedDescription);
        DigitalCard updatedCard = digitalCardRepository.save(card);
        return mapEntityToDto(updatedCard);
    }

    private DigitalCardDto mapEntityToDto(DigitalCard card) {
        DigitalCardDto dto = new DigitalCardDto();
        dto.setId(card.getId());
        dto.setName(card.getName());
        dto.setJobTitle(card.getJobTitle());
        dto.setCompany(card.getCompany());
        dto.setEmail(card.getEmail());
        dto.setPhone(card.getPhone());
        dto.setDescription(card.getDescription());
        dto.setWebsiteUrl(card.getWebsiteUrl());
        dto.setProfileImageUrl(card.getProfileImageUrl());
        dto.setAudioIntroUrl(card.getAudioIntroUrl());
        dto.setThemeColor(card.getThemeColor());
        dto.setFontFamily(card.getFontFamily());
        dto.setLayoutType(card.getLayoutType());
        dto.setBackgroundColor(card.getBackgroundColor());
        dto.setLinkedinUrl(card.getLinkedinUrl());
        dto.setGithubUrl(card.getGithubUrl());
        dto.setTwitterUrl(card.getTwitterUrl());
        dto.setCalendlyUrl(card.getCalendlyUrl());
        dto.setPortfolioUrl(card.getPortfolioUrl());
        dto.setQrCodeUrl(card.getQrCodeUrl());
        dto.setUniqueSlug(card.getUniqueSlug());
        dto.setIsPublic(card.getIsPublic());
        dto.setCreatedAt(card.getCreatedAt());
        dto.setUpdatedAt(card.getUpdatedAt());
        dto.setUserId(card.getUser().getId());
        return dto;
    }

    private void mapDtoToEntity(DigitalCardDto dto, DigitalCard card) {
        card.setName(dto.getName());
        card.setJobTitle(dto.getJobTitle());
        card.setCompany(dto.getCompany());
        card.setEmail(dto.getEmail());
        card.setPhone(dto.getPhone());
        card.setDescription(dto.getDescription());
        card.setWebsiteUrl(dto.getWebsiteUrl());
        card.setProfileImageUrl(dto.getProfileImageUrl());
        card.setAudioIntroUrl(dto.getAudioIntroUrl());
        card.setThemeColor(dto.getThemeColor());
        card.setFontFamily(dto.getFontFamily());
        card.setLayoutType(dto.getLayoutType());
        card.setBackgroundColor(dto.getBackgroundColor());
        card.setLinkedinUrl(dto.getLinkedinUrl());
        card.setGithubUrl(dto.getGithubUrl());
        card.setTwitterUrl(dto.getTwitterUrl());
        card.setCalendlyUrl(dto.getCalendlyUrl());
        card.setPortfolioUrl(dto.getPortfolioUrl());
        card.setIsPublic(dto.getIsPublic());
    }
}


package com.connectifyapp.connectifyapp_backend.service;

import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
public class GeminiAIServiceTest {

    @Mock
    private ChatClient chatClient;

    @InjectMocks
    private GeminiAIService geminiAIService;

    @Test
    void generateProfessionBasedTheme_onChatClientError_returnsDefaultTheme() {
        when(chatClient.prompt()).thenThrow(new RuntimeException("ai down"));

        String result = geminiAIService.generateProfessionBasedTheme("Developer");

        assertThat(result).isNotNull();
        assertThat(result).contains("\"primaryColor\"");
    }
}

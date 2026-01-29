package com.connectifyapp.connectifyapp_backend.controller;

import com.connectifyapp.connectifyapp_backend.service.GeminiAIService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = AIController.class)
@AutoConfigureMockMvc(addFilters = false)
public class AIControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private GeminiAIService geminiAIService;

    @Test
    void generateDescription_returnsGeneratedText() throws Exception {
        when(geminiAIService.generateProfileDescription(anyString(), anyString(), anyString(), anyString(), anyString()))
                .thenReturn("Generated description");

        String payload = "{\"name\":\"A\",\"jobTitle\":\"Dev\"}";

        mockMvc.perform(post("/ai/generate-description")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.generatedDescription").value("Generated description"));
    }

    @Test
    void themeSuggestion_returnsTheme() throws Exception {
        when(geminiAIService.generateProfessionBasedTheme("Developer")).thenReturn("{\"primaryColor\":\"#fff\"}");

        mockMvc.perform(get("/ai/theme-suggestion/Developer"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.profession").value("Developer"));
    }
}

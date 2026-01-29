package com.connectifyapp.connectifyapp_backend.controller;

import com.connectifyapp.connectifyapp_backend.dto.DigitalCardDto;
import com.connectifyapp.connectifyapp_backend.service.DigitalCardService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = DigitalCardController.class)
@AutoConfigureMockMvc(addFilters = false)
public class DigitalCardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DigitalCardService digitalCardService;

    @Test
    void createCard_returnsCreatedCard() throws Exception {
        DigitalCardDto saved = new DigitalCardDto();
        saved.setId(10L);
        saved.setName("Alice");

        when(digitalCardService.createCard(any())).thenReturn(saved);

        String payload = "{\"name\":\"Alice\",\"jobTitle\":\"Eng\"}";

        mockMvc.perform(post("/cards")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10));
    }
}

package com.connectifyapp.connectifyapp_backend.controller;

import com.connectifyapp.connectifyapp_backend.service.AudioService;
import com.connectifyapp.connectifyapp_backend.service.AudioStreamingService;
import com.connectifyapp.connectifyapp_backend.service.DigitalCardService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = AudioController.class)
@AutoConfigureMockMvc(addFilters = false)
public class AudioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AudioService audioService;

    @MockBean
    private AudioStreamingService audioStreamingService;

    @MockBean
    private DigitalCardService digitalCardService;

    @Test
    void streamAudio_delegatesToStreamingService() throws Exception {
        Resource res = new ByteArrayResource("hello".getBytes());
        when(audioStreamingService.streamAudio("sample.mp3", null)).thenReturn(
                org.springframework.http.ResponseEntity.ok().body(res)
        );

        mockMvc.perform(get("/audio/stream/sample.mp3"))
                .andExpect(status().isOk());
    }
}

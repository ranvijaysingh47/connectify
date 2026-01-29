package com.connectifyapp.connectifyapp_backend.controller;

import com.connectifyapp.connectifyapp_backend.service.DigitalCardService;
import com.connectifyapp.connectifyapp_backend.service.EnhancedQrCodeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = QrCodeController.class)
@AutoConfigureMockMvc(addFilters = false)
public class QrCodeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EnhancedQrCodeService qrCodeService;

    @MockBean
    private DigitalCardService digitalCardService;

    @Test
    void getQRCodeForCard_returnsBase64() throws Exception {
        when(qrCodeService.getOrGenerateQRCode(1L)).thenReturn("base64data");

        mockMvc.perform(get("/qr-code/card/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.qrCode").value("base64data"));
    }
}

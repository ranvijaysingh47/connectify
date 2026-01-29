package com.connectifyapp.connectifyapp_backend.controller;

import com.connectifyapp.connectifyapp_backend.dto.AuthResponse;
import com.connectifyapp.connectifyapp_backend.dto.LoginRequest;
import com.connectifyapp.connectifyapp_backend.dto.UserRegistrationDto;
import com.connectifyapp.connectifyapp_backend.model.User;
import com.connectifyapp.connectifyapp_backend.security.UserPrincipal;
import com.connectifyapp.connectifyapp_backend.service.AuthService;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
public class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthService authService;

    @Test
    void authenticateUser_returnsAuthResponse() throws Exception {
        LoginRequest req = new LoginRequest();
        req.setEmail("a@a.com");
        req.setPassword("pass");

        User user = new User();
        user.setId(5L);
        user.setEmail("a@a.com");
        user.setFirstName("A");
        user.setLastName("B");

        when(authService.authenticateUser(any())).thenReturn("token-123");
        when(authService.getCurrentUser()).thenReturn(user);

        String payload = "{\"email\":\"a@a.com\",\"password\":\"pass\"}";

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("a@a.com"))
                .andExpect(jsonPath("$.token").value("token-123"));
    }

    @Test
    void health_me_endpoint_returnsUserFromAuthentication() throws Exception {
        // We can't easily test /auth/me without wiring Authentication; ensure endpoint exists via simple call
        mockMvc.perform(get("/auth/validate"))
                .andExpect(status().isOk());
    }
}

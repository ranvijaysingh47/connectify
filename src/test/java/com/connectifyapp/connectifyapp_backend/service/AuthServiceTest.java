package com.connectifyapp.connectifyapp_backend.service;

import com.connectifyapp.connectifyapp_backend.dto.LoginRequest;
import com.connectifyapp.connectifyapp_backend.dto.UserRegistrationDto;
import com.connectifyapp.connectifyapp_backend.exception.BusinessException;
import com.connectifyapp.connectifyapp_backend.model.User;
import com.connectifyapp.connectifyapp_backend.repository.UserRepository;
import com.connectifyapp.connectifyapp_backend.security.JwtUtils;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtils jwtUtils;

    @InjectMocks
    private AuthService authService;

    @Test
    void authenticateUser_success_returnsToken() {
        LoginRequest req = new LoginRequest();
        req.setEmail("a@a.com");
        req.setPassword("pass");

        Authentication auth = mock(Authentication.class);
        when(authenticationManager.authenticate(any())).thenReturn(auth);
        when(jwtUtils.generateJwtToken(auth)).thenReturn("token-123");

        String token = authService.authenticateUser(req);
        assertThat(token).isEqualTo("token-123");
    }

    @Test
    void registerUser_whenEmailExists_throws() {
        UserRegistrationDto dto = new UserRegistrationDto();
        dto.setEmail("exists@a.com");
        dto.setPassword("p");

        when(userRepository.existsByEmail(dto.getEmail())).thenReturn(true);

        assertThatThrownBy(() -> authService.registerUser(dto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Email is already taken");
    }

    @Test
    void getCurrentUser_whenNotAuthenticated_throws() {
        // SecurityContextHolder is not set in these unit tests, so getCurrentUser should throw
        assertThatThrownBy(() -> authService.getCurrentUser())
                .isInstanceOf(BusinessException.class);
    }
}

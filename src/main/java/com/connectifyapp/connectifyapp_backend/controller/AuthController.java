package com.connectifyapp.connectifyapp_backend.controller;

import com.connectifyapp.connectifyapp_backend.dto.AuthResponse;
import com.connectifyapp.connectifyapp_backend.dto.LoginRequest;
import com.connectifyapp.connectifyapp_backend.dto.UserRegistrationDto;
import com.connectifyapp.connectifyapp_backend.model.User;
import com.connectifyapp.connectifyapp_backend.security.UserPrincipal;
import com.connectifyapp.connectifyapp_backend.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "*", maxAge = 3600)
@Tag(name = "Authentication", description = "Authentication endpoints")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "Authenticate user and return JWT token")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        String jwt = authService.authenticateUser(loginRequest);
        User user = authService.getCurrentUser();

        AuthResponse authResponse = new AuthResponse(
                jwt,
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getRole().toString()
        );

        return ResponseEntity.ok(authResponse);
    }

    @PostMapping("/register")
    @Operation(summary = "Register a new user")
    public ResponseEntity<?> registerUser(@Valid @RequestBody UserRegistrationDto registrationDto) {
        User user = authService.registerUser(registrationDto);

        // Auto-login after registration
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail(registrationDto.getEmail());
        loginRequest.setPassword(registrationDto.getPassword());

        String jwt = authService.authenticateUser(loginRequest);

        AuthResponse authResponse = new AuthResponse(
                jwt,
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getRole().toString()
        );

        return ResponseEntity.ok(authResponse);
    }

    @GetMapping("/me")
    @Operation(summary = "Get current user details")
    public ResponseEntity<?> getCurrentUser(Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();

        Map<String, Object> response = new HashMap<>();
        response.put("id", userPrincipal.getId());
        response.put("email", userPrincipal.getEmail());
        response.put("firstName", userPrincipal.getFirstName());
        response.put("lastName", userPrincipal.getLastName());
        response.put("role", userPrincipal.getAuthorities().iterator().next().getAuthority());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/validate")
    @Operation(summary = "Validate JWT token")
    public ResponseEntity<?> validateToken() {
        User user = authService.getCurrentUser();

        Map<String, Object> response = new HashMap<>();
        response.put("valid", true);
        response.put("userId", user.getId());
        response.put("email", user.getEmail());

        return ResponseEntity.ok(response);
    }
}

package com.connectifyapp.connectifyapp_backend.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.*;

public class GlobalExceptionHandlerTest {

    @Test
    void handleBusinessException_returnsBadRequest() {
        GlobalExceptionHandler h = new GlobalExceptionHandler();
        BusinessException ex = new BusinessException("bad");
        ResponseEntity<ErrorResponse> resp = h.handleBusinessException(ex);
        assertThat(resp.getStatusCodeValue()).isEqualTo(400);
        assertThat(resp.getBody().getMessage()).isEqualTo("bad");
    }

    @Test
    void handleResourceNotFound_returnsNotFound() {
        GlobalExceptionHandler h = new GlobalExceptionHandler();
        ResourceNotFoundException ex = new ResourceNotFoundException("X","id",1L);
        ResponseEntity<ErrorResponse> resp = h.handleResourceNotFound(ex);
        assertThat(resp.getStatusCodeValue()).isEqualTo(404);
    }

    @Test
    void handleGlobalException_returnsServerError() {
        GlobalExceptionHandler h = new GlobalExceptionHandler();
        ResponseEntity<ErrorResponse> resp = h.handleGlobalException(new RuntimeException("boom"));
        assertThat(resp.getStatusCodeValue()).isEqualTo(500);
    }
}

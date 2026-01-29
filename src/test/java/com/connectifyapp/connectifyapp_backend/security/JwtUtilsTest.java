package com.connectifyapp.connectifyapp_backend.security;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import org.springframework.security.core.Authentication;

import static org.assertj.core.api.Assertions.*;

public class JwtUtilsTest {

    @Test
    void validate_and_parse_token() {
        JwtUtils utils = new JwtUtils();
        ReflectionTestUtils.setField(utils, "jwtSecret", "01234567890123456789012345678901");
        ReflectionTestUtils.setField(utils, "jwtExpirationMs", 3600000);

        Authentication auth = new Authentication() {
            @Override public String getName() { return "a@a.com"; }
            @Override public void setAuthenticated(boolean isAuthenticated) throws IllegalArgumentException {}
            @Override public boolean isAuthenticated() { return true; }
            @Override public Object getPrincipal() { return new UserPrincipal(1L, "a@a.com", "pwd", "F", "L", java.util.List.of()); }
            @Override public Object getDetails() { return null; }
            @Override public Object getCredentials() { return null; }
            @Override public java.util.Collection getAuthorities() { return java.util.List.of(); }
        };

        String token = utils.generateJwtToken(auth);
        assertThat(utils.validateJwtToken(token)).isTrue();
        assertThat(utils.getEmailFromJwtToken(token)).isEqualTo("a@a.com");
    }
}

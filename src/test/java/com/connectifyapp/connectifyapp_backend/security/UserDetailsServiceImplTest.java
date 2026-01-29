package com.connectifyapp.connectifyapp_backend.security;

import com.connectifyapp.connectifyapp_backend.model.User;
import com.connectifyapp.connectifyapp_backend.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserDetailsServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserDetailsServiceImpl service;

    @Test
    void loadUserByUsername_returnsUserPrincipal() {
        User u = new User();
        u.setId(2L);
        u.setEmail("a@a.com");
        u.setPassword("pwd");
        u.setRole(User.UserRole.USER);

        when(userRepository.findByEmail("a@a.com")).thenReturn(Optional.of(u));

        var details = service.loadUserByUsername("a@a.com");
        assertThat(details.getUsername()).isEqualTo("a@a.com");
    }
}

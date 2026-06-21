package com.nefora.backend.service;

import com.nefora.backend.dto.request.SignupRequest;
import com.nefora.backend.exception.BadRequestException;
import com.nefora.backend.repository.PasswordResetTokenRepository;
import com.nefora.backend.repository.UserRepository;
import com.nefora.backend.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

class AuthServiceTest {

    private UserRepository userRepository;
    private PasswordResetTokenRepository tokenRepository;
    private PasswordEncoder passwordEncoder;
    private JwtUtil jwtUtil;
    private AuditLogService auditLogService;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        userRepository = Mockito.mock(UserRepository.class);
        tokenRepository = Mockito.mock(PasswordResetTokenRepository.class);
        passwordEncoder = Mockito.mock(PasswordEncoder.class);
        jwtUtil = Mockito.mock(JwtUtil.class);
        auditLogService = Mockito.mock(AuditLogService.class);
        
        authService = new AuthService(userRepository, tokenRepository, passwordEncoder, jwtUtil, auditLogService);
    }

    @Test
    void signup_whenEmailExists_shouldThrowBadRequestException() {
        SignupRequest request = new SignupRequest();
        request.setUsername("testuser");
        request.setEmail("test@nefora.com");
        request.setPassword("password123");

        when(userRepository.existsByEmail("test@nefora.com")).thenReturn(true);

        assertThrows(BadRequestException.class, () -> {
            authService.signup(request, "127.0.0.1");
        });
    }
}

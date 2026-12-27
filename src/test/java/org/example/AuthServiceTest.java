package org.example;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthServiceTest {
    private final AuthAccountRepository accountRepository = mock(AuthAccountRepository.class);
    private final PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
    private final JwtService jwtService = mock(JwtService.class);
    private final UserSessionCache userSessionCache = mock(UserSessionCache.class);
    private final AuthService authService =
            new AuthService(accountRepository, passwordEncoder, jwtService, userSessionCache);

    @Test
    void registerNormalizesEmailAndStoresOnlyEncodedPassword() {
        when(accountRepository.existsByEmail("recruiter@example.com")).thenReturn(false);
        when(passwordEncoder.encode("secure-password")).thenReturn("password-hash");
        when(jwtService.generateToken(eq("recruiter@example.com"), anyString())).thenReturn("signed-token");
        when(jwtService.getExpirationMs()).thenReturn(3_600_000L);

        AuthResponse result = authService.register(
                new AuthRequest(" Recruiter@Example.com ", "secure-password")
        );

        verify(accountRepository).saveAndFlush(any(AuthAccount.class));
        verify(passwordEncoder).encode("secure-password");
        verify(userSessionCache).cache(anyString(), eq("recruiter@example.com"), any(Instant.class));
        assertEquals("recruiter@example.com", result.email());
        assertEquals("signed-token", result.token());
    }

    @Test
    void loginRequiresMatchingPassword() {
        AuthAccount account = new AuthAccount("recruiter@example.com", "password-hash");
        when(accountRepository.findByEmail("recruiter@example.com")).thenReturn(Optional.of(account));
        when(passwordEncoder.matches("wrong-password", "password-hash")).thenReturn(false);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> authService.login(new AuthRequest("recruiter@example.com", "wrong-password"))
        );

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
    }

    @Test
    void registrationRejectsExistingEmail() {
        when(accountRepository.existsByEmail("recruiter@example.com")).thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> authService.register(new AuthRequest("recruiter@example.com", "secure-password"))
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
    }
}

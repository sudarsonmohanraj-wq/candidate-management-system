package org.example;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

@Service
public class AuthService {
    private final AuthAccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserSessionCache userSessionCache;

    public AuthService(
            AuthAccountRepository accountRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            UserSessionCache userSessionCache
    ) {
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.userSessionCache = userSessionCache;
    }

    @Transactional
    public AuthResponse register(AuthRequest request) {
        String email = normalizeEmail(request.email());
        validatePasswordLength(request.password());
        if (accountRepository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An account with this email already exists");
        }

        AuthAccount account = new AuthAccount(email, passwordEncoder.encode(request.password()));
        try {
            accountRepository.saveAndFlush(account);
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "An account with this email already exists",
                    exception
            );
        }
        return createResponse(account.getEmail());
    }

    @Transactional(readOnly = true)
    public AuthResponse login(AuthRequest request) {
        String email = normalizeEmail(request.email());
        validatePasswordLength(request.password());
        AuthAccount account = accountRepository.findByEmail(email)
                .orElseThrow(() -> invalidCredentials());
        if (!passwordEncoder.matches(request.password(), account.getPasswordHash())) {
            throw invalidCredentials();
        }
        return createResponse(account.getEmail());
    }

    private AuthResponse createResponse(String email) {
        String sessionId = UUID.randomUUID().toString();
        String token = jwtService.generateToken(email, sessionId);
        userSessionCache.cache(
                sessionId,
                email,
                Instant.now().plusMillis(jwtService.getExpirationMs())
        );
        return new AuthResponse(token, "Bearer", email);
    }

    public void logout(String token) {
        userSessionCache.invalidate(jwtService.extractSessionId(token));
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private void validatePasswordLength(String password) {
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password must not exceed 72 UTF-8 bytes");
        }
    }

    private ResponseStatusException invalidCredentials() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
    }
}

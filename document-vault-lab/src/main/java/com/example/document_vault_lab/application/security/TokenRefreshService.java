package com.example.document_vault_lab.application.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.document_vault_lab.domain.AuthResponse;
import com.example.document_vault_lab.domain.RefreshToken;
import com.example.document_vault_lab.domain.User;
import com.example.document_vault_lab.domain.UserAdapter;
import com.example.document_vault_lab.infraestructure.persistence.RefreshTokenRepository;
import com.example.document_vault_lab.infraestructure.persistence.UserRepository;

@Service
public class TokenRefreshService {

    private static final Duration VALIDITY = Duration.ofDays(7);

    private final RefreshTokenRepository refreshTokens;
    private final UserRepository users;
    private final TokenGenerator tokenGenerator;
    private final SecureRandom random = new SecureRandom();

    public TokenRefreshService(RefreshTokenRepository refreshTokens, UserRepository users,
            TokenGenerator tokenGenerator) {
        this.refreshTokens = refreshTokens;
        this.users = users;
        this.tokenGenerator = tokenGenerator;
    }

    @Transactional
    public String generate(String username) {
        // 1. Buscar el usuario dueño del token
        User user = users.findByUsername(username)
                .orElseThrow(() -> new IllegalStateException("Usuario no encontrado"));

        return createToken(user);
    }

    @Transactional
    public AuthResponse rotate(String token) {
        RefreshToken current = findToken(token);
        if (current.isRevoked() || current.isExpired()) {
            throw invalidToken();
        }

        User user = current.getUser();
        var roles = new UserAdapter(user).getAuthorities().stream()
                .map(GrantedAuthority::getAuthority).toList();
        current.revoke();
        String accessToken = tokenGenerator.generate(user.getUsername(), roles);
        String refreshToken = createToken(user);
        return new AuthResponse(accessToken, refreshToken);
    }

    @Transactional
    public void revoke(String token) {
        findToken(token).revoke();
    }

    private RefreshToken findToken(String token) {
        if (token == null || !token.matches("[A-Za-z0-9_-]{43}")) {
            throw invalidToken();
        }
        return refreshTokens.findByHash(hash(token))
                .orElseThrow(TokenRefreshService::invalidToken);
    }

    private String createToken(User user) {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        refreshTokens.save(new RefreshToken(hash(token), user, Instant.now().plus(VALIDITY)));

        return token;
    }

    private static ResponseStatusException invalidToken() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token inválido o caducado");
    }

    private String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest); // 64 caracteres
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
package com.example.document_vault_lab.application.security;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.document_vault_lab.domain.AuthResponse;

@Service
public class AuthService {

    private final TokenGenerator tokenGenerator;
    private final TokenRefreshService tokenRefreshService;

    public AuthService(TokenGenerator tokenGenerator, TokenRefreshService tokenRefreshService) {
        this.tokenGenerator = tokenGenerator;
        this.tokenRefreshService = tokenRefreshService;
    }

    public AuthResponse execute(String username, List<String> roles) {
        String token = tokenGenerator.generate(username, roles);

        String refresh_token = tokenRefreshService.generate(username);

        return new AuthResponse(token, refresh_token);
    }

}

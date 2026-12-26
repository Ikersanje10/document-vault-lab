package com.example.document_vault_lab.infraestructure.security;

import java.io.IOException;

import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import com.example.document_vault_lab.application.security.GoogleLoginService;
import com.example.document_vault_lab.application.security.TokenRefreshService;
import com.example.document_vault_lab.domain.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class GoogleSuccessHandler implements AuthenticationSuccessHandler {

    private final GoogleLoginService googleLoginService;
    private final TokenRefreshService tokenRefreshService;

    public GoogleSuccessHandler(GoogleLoginService googleLoginService, TokenRefreshService tokenRefreshService) {
        this.googleLoginService = googleLoginService;
        this.tokenRefreshService = tokenRefreshService;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
            Authentication authentication) throws IOException, ServletException {

        OidcUser oidcUser = (OidcUser) authentication.getPrincipal();

        User user = googleLoginService.findOrCreate(oidcUser.getIssuer().toString(), oidcUser.getSubject(),
                oidcUser.getEmail());

        String refreshToken = tokenRefreshService.generate(user.getUsername());
        response.addHeader(HttpHeaders.SET_COOKIE, RefreshTokenCookie.create(refreshToken).toString());
        response.setHeader(HttpHeaders.CACHE_CONTROL, "no-store");
        response.setHeader(HttpHeaders.PRAGMA, "no-cache");
        response.sendRedirect("http://localhost:3000/");
    }

}

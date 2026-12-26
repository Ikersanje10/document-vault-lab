package com.example.document_vault_lab.interfaces.rest;

import java.time.Duration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.example.document_vault_lab.application.security.AuthService;
import com.example.document_vault_lab.application.security.TokenRefreshService;
import com.example.document_vault_lab.domain.AuthResponse;
import com.example.document_vault_lab.domain.UserRequest;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@RestController
@CrossOrigin(origins = "http://localhost:3000")
public class UserController {

    private final AuthenticationManager authenticationManager;
    private final SessionAuthenticationStrategy sessionAuthenticationStrategy;

    private final AuthService authService;
    private final TokenRefreshService tokenRefreshService;

    private final SecurityContextRepository securityContextRepository = new HttpSessionSecurityContextRepository();

    public UserController(AuthenticationManager authenticationManager,
            SessionAuthenticationStrategy sessionAuthenticationStrategy, AuthService authService,
            TokenRefreshService tokenRefreshService) {
        this.authenticationManager = authenticationManager;
        this.sessionAuthenticationStrategy = sessionAuthenticationStrategy;
        this.authService = authService;
        this.tokenRefreshService = tokenRefreshService;
    }

    @GetMapping("/csrf")
    public CsrfToken token(CsrfToken token) {
        return token;
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody UserRequest payload, HttpServletRequest request,
            HttpServletResponse response) {

        Authentication auth = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(payload.Username(), payload.password()));

        AuthResponse tokens = authService.execute(auth.getName(),
                auth.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList());

        return tokenResponse(tokens);
    }

    @PostMapping("/auth/refresh")
    public ResponseEntity<String> refresh(
            @CookieValue(name = "refresh_token", required = false) String refreshToken) {
        return tokenResponse(tokenRefreshService.rotate(refreshToken));
    }

    private ResponseEntity<String> tokenResponse(AuthResponse tokens) {
        ResponseCookie cookie = ResponseCookie.from("refresh_token", tokens.refresh_token())
                .httpOnly(true)
                .secure(false)
                .sameSite("Lax")
                .path("/auth")
                .maxAge(Duration.ofDays(7))
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .header(HttpHeaders.PRAGMA, "no-cache")
                .body(tokens.token());
    }

    @PostMapping("/auth/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request, HttpServletResponse response,
            Authentication authentication,
            @CookieValue(name = "refresh_token", required = false) String refreshToken) {

        tokenRefreshService.revoke(refreshToken);
        new SecurityContextLogoutHandler().logout(request, response, authentication);
        return ResponseEntity.noContent().build();
    }

}

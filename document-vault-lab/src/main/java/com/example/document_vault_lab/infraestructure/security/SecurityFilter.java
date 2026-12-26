package com.example.document_vault_lab.infraestructure.security;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class SecurityFilter extends OncePerRequestFilter {

    private static final Duration MAX = Duration.ofMinutes(30);

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session != null
                && session.getAttribute("authenticatedAt") instanceof Instant loginTime
                && !Instant.now().isBefore(loginTime.plus(MAX))) {
            session.invalidate();
            SecurityContextHolder.clearContext();

            if ("POST".equals(request.getMethod())
                    && "/login".equals(request.getServletPath())) {
                filterChain.doFilter(request, response);
                return;
            }

            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return; // no sigue hacia el controlador
        }

        filterChain.doFilter(request, response);
    }

}

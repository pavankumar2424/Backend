package com.bank.notification.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.List;

@Component
public class InternalNotificationAuthFilter extends OncePerRequestFilter {

    private final byte[] internalSecret;

    public InternalNotificationAuthFilter(
            @Value("${app.notification.internal-secret}") String secret) {

        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException(
                    "Notification internal secret is not configured");
        }

        this.internalSecret =
                secret.getBytes(StandardCharsets.UTF_8);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI()
                .equals("/internal/notifications/events");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain)
            throws ServletException, IOException {

        String suppliedSecret =
                request.getHeader("X-Internal-Secret");

        if (suppliedSecret == null ||
                !MessageDigest.isEqual(
                        internalSecret,
                        suppliedSecret.getBytes(StandardCharsets.UTF_8))) {

            response.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        var authentication =
                new UsernamePasswordAuthenticationToken(
                        "kyc-service",
                        null,
                        List.of(new SimpleGrantedAuthority(
                                "ROLE_INTERNAL")));

        SecurityContextHolder.getContext()
                .setAuthentication(authentication);

        chain.doFilter(request, response);
    }
}
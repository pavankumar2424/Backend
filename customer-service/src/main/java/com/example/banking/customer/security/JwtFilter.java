package com.example.banking.customer.security;

import com.example.banking.customer.client.AuthClient;
import feign.FeignException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final AuthClient authClient;

    public JwtFilter(JwtUtil jwtUtil, AuthClient authClient) {
        this.jwtUtil = jwtUtil;
        this.authClient = authClient;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String header = request.getHeader("Authorization");

        if (header == null || !header.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = header.substring(7);

        try {
            // 1. Validate JWT locally
            if (!jwtUtil.validateToken(token)) {
                response.sendError(401, "Invalid JWT token");
                return;
            }

            // 2. Resolve verified identity through Auth Service
            AuthClient.AuthIdentity identity = authClient.me(header);

            if (identity == null
                    || identity.userId() == null
                    || identity.email() == null
                    || identity.role() == null) {

                response.sendError(401, "Invalid authenticated identity");
                return;
            }

            // 3. Ensure Auth response matches the validated JWT
            String jwtEmail = jwtUtil.extractEmail(token);
            String jwtRole = jwtUtil.extractRole(token);

            if (!identity.email().equalsIgnoreCase(jwtEmail)
                    || !identity.role().equals(jwtRole)) {

                response.sendError(401, "Identity verification failed");
                return;
            }

            // 4. Preserve numeric user ID expected by CustomerController
            String role = jwtRole.startsWith("ROLE_")
                    ? jwtRole
                    : "ROLE_" + jwtRole;

            var authentication =
                    new UsernamePasswordAuthenticationToken(
                            String.valueOf(identity.userId()),
                            null,
                            List.of(new SimpleGrantedAuthority(role))
                    );

            SecurityContextHolder.getContext()
                    .setAuthentication(authentication);

        } catch (FeignException ex) {
            SecurityContextHolder.clearContext();
            response.sendError(503, "Auth Service unavailable or identity lookup failed");
            return;

        } catch (Exception ex) {
            SecurityContextHolder.clearContext();
            response.sendError(401, "JWT authentication failed");
            return;
        }

        filterChain.doFilter(request, response);
    }
}
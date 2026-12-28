package com.nova.banking.account.security;

import com.nova.banking.account.client.AuthClient;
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
            // Validate JWT locally
            if (!jwtUtil.validateToken(token)) {
                response.sendError(401, "Invalid JWT token");
                return;
            }

            // Retrieve numeric identity from Auth Service
            AuthClient.AuthIdentity identity = authClient.me(header);

            if (identity == null
                    || identity.userId() == null
                    || identity.email() == null
                    || identity.role() == null) {

                response.sendError(401, "Invalid authenticated identity");
                return;
            }

            // Verify Auth response matches JWT
            String jwtEmail = jwtUtil.extractEmail(token);
            String jwtRole = jwtUtil.extractRole(token);

            if (!identity.email().equalsIgnoreCase(jwtEmail)
                    || !identity.role().equals(jwtRole)) {

                response.sendError(401, "Identity verification failed");
                return;
            }

            // Preserve numeric user ID for AccountController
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

            if (ex.status() == 401 || ex.status() == 403) {
                response.sendError(401, "Authentication rejected");
            } else {
                response.sendError(503, "Auth Service identity lookup unavailable");
            }
            return;

        } catch (Exception ex) {
            SecurityContextHolder.clearContext();
            response.sendError(401, "JWT authentication failed");
            return;
        }

        filterChain.doFilter(request, response);
    }
}
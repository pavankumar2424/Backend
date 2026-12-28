package com.nova.banking.auth.controller;

import com.nova.banking.auth.entity.UserSession;
import com.nova.banking.auth.repository.UserSessionRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/internal/auth")
public class InternalAuthController {
    private final UserSessionRepository sessions;
    private final byte[] internalSecret;

    public InternalAuthController(UserSessionRepository sessions,
            @Value("${INTERNAL_SECRET}") String internalSecret) {
        this.sessions = sessions;
        this.internalSecret = internalSecret.getBytes(StandardCharsets.UTF_8);
    }

    @GetMapping("/sessions/{sessionId}")
    @Transactional(readOnly = true)
    public SessionInfo verify(@PathVariable String sessionId,
            @RequestHeader(value = "X-Internal-Secret", required = false) String suppliedSecret) {
        if (suppliedSecret == null || !MessageDigest.isEqual(internalSecret,
                suppliedSecret.getBytes(StandardCharsets.UTF_8))) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Internal identity required.");
        }

        UserSession session = sessions.findByTokenId(sessionId).orElse(null);
        if (session == null || session.revoked || !session.expiresAt.isAfter(Instant.now())
                || session.user == null || !session.user.active) {
            return new SessionInfo(null, null, false);
        }
        return new SessionInfo(session.user.email, session.user.role, true);
    }

    public record SessionInfo(String userId, String role, boolean active) {}
}

package com.nova.banking.auth.controller;

import org.springframework.web.bind.annotation.*;

import com.nova.banking.auth.dto.AuthResponse;
import com.nova.banking.auth.dto.LoginRequest;
import com.nova.banking.auth.dto.RefreshRequest;
import com.nova.banking.auth.dto.RegisterRequest;
import com.nova.banking.auth.entity.User;
import com.nova.banking.auth.repository.UserRepository;
import com.nova.banking.auth.security.JwtUtil;
import com.nova.banking.auth.service.AuthServiceImpl;
import io.jsonwebtoken.Claims;

import jakarta.validation.Valid;

import org.springframework.http.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

	private final AuthServiceImpl authServiceImpl;
	private final JwtUtil jwtUtil;

	public AuthController(AuthServiceImpl authServiceImpl, JwtUtil jwtUtil) {
		super();
		this.authServiceImpl = authServiceImpl;
		this.jwtUtil = jwtUtil;
	}

	// REGISTER

	@PostMapping("/register")
	public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {

		Long userId = authServiceImpl.register(request);

		return ResponseEntity.status(201).body(Map.of("userId", userId));
	}

	// LOGIN

	@PostMapping("/login")
	public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {

		return ResponseEntity.ok(authServiceImpl.login(request));
	}

	// REFRESH TOKEN

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(
        @Valid @RequestBody RefreshRequest request
    ) {

        return ResponseEntity.ok(
            authServiceImpl.refreshToken(request)
        );
    }

 // LOGOUT CURRENT SESSION
/*
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
        @RequestHeader("Authorization") String authorization
    ) {

        authServiceImpl.logout(extractToken(authorization));

        return ResponseEntity.noContent().build();
    }
*/
    // LOGOUT ALL DEVICES

    @PostMapping("/logout-all")
    public ResponseEntity<Void> logoutAll(
        @RequestHeader("Authorization") String authorization
    ) {

        authServiceImpl.logoutAllDevices(
        		extractToken(authorization)
        );

        return ResponseEntity.noContent().build();
    }

    // ACTIVE SESSIONS

    @GetMapping("/sessions")
    public ResponseEntity<List<String>> sessions(
        @RequestHeader("Authorization") String authorization
    ) {

        return ResponseEntity.ok(
            authServiceImpl.getActiveSessions(
            		extractToken(authorization)
            )
        );
    }
    
    // CURRENT AUTHENTICATED USER

    @GetMapping("/me")
    public Map<String, Object> me(
        @RequestHeader("Authorization") String authorization
    ) {
        Claims claims = jwtUtil.validateToken(extractToken(authorization));

        return Map.of(
            "userId", claims.get("userId", Long.class),
            "email", claims.getSubject(),
            "role", claims.get("role", String.class)
        );
    }

    private String extractToken(String authorization) {

        if (authorization == null ||
            !authorization.startsWith("Bearer ")) {

            throw new org.springframework.web.server
                .ResponseStatusException(
                    org.springframework.http.HttpStatus.UNAUTHORIZED,
                    "Bearer token required"
                );
        }

        return authorization.substring(7);
    }
}
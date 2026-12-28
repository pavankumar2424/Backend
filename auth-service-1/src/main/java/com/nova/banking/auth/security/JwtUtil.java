package com.nova.banking.auth.security;

import java.util.Date;
import java.util.UUID;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil {

	private final SecretKey secretKey;

	private final long expiration;

	public JwtUtil(

			@Value("${app.jwt.secret}") String secret,

			@Value("${app.jwt.expiration}") long expiration) {

		// Use the same UTF-8 text secret configured in application.properties.
		this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(java.nio.charset.StandardCharsets.UTF_8));

		this.expiration = expiration;

	}

	// Generate a signed JWT containing email and role.

	public String generateToken(Long userId, String email, String role, String tokenId) {

		return Jwts.builder()

				.subject(email)

				.issuer("nova-training-bank")

				.id(tokenId)
				.claim("userId", userId)
				.claim("role", role)

				.issuedAt(new Date())

				.expiration(new Date(System.currentTimeMillis()

						+ expiration))

				.signWith(secretKey, Jwts.SIG.HS256)

				.compact();

	}

	// Extract email from a verified JWT.

	public String extractEmail(String token) {

		return Jwts.parser()

				.verifyWith(secretKey)

				.build()

				.parseSignedClaims(token)

				.getPayload()

				.getSubject();

	}

	// Validate signature and expiration.

	public Claims validateToken(String token) {


			return Jwts.parser()

					.verifyWith(secretKey)

					.build()

					.parseSignedClaims(token)
					.getPayload();

	}

	public String extractRole(String token) {

		return Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token).getPayload().get("role",
				String.class);
	}

	public String generateTokenId() {
		return UUID.randomUUID().toString();
	}
}
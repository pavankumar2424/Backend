package com.example.banking.customer.security;

import java.util.Base64;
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

		// Decode the Base64 secret to create the signing key.

		byte[] keyBytes =
		        secret.getBytes(java.nio.charset.StandardCharsets.UTF_8);

		this.secretKey = Keys.hmacShaKeyFor(keyBytes);

		this.expiration = expiration;

	}

	// Generate a signed JWT containing email and role.

	public String generateToken(String email, String role, String tokenId) {

		return Jwts.builder()

				.subject(email)

				.id(tokenId).claim("role", role)

				.issuedAt(new Date())

				.expiration(new Date(System.currentTimeMillis()

						+ expiration))

				.signWith(secretKey)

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

	public boolean validateToken(String token) {

	    try {
	        Jwts.parser()
	            .verifyWith(secretKey)
	            .requireIssuer("nova-training-bank")
	            .build()
	            .parseSignedClaims(token);

	        return true;

	    } catch (JwtException | IllegalArgumentException ex) {
	        return false;
	    }
	}

	public String extractRole(String token) {

		return Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token).getPayload().get("role",
				String.class);
	}

	public Long extractUserId(String token) {

		return Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token).getPayload().get("userId",
				Long.class);
	}

	public String generateTokenId() {
		return UUID.randomUUID().toString();
	}
}

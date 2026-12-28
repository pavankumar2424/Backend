package com.nova.banking.apigateway.security;

import java.util.Base64;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil {

	private final SecretKey secretKey;
	 
	public JwtUtil(@Value("${jwt.secret-base64}") String secret) {
 
		this.secretKey = Keys.hmacShaKeyFor(
				Base64.getDecoder().decode(secret));
	}
 
	public boolean validateToken(String token) {
 
		try {
			Jwts.parser()
			.verifyWith(secretKey)
			.build()
			.parseSignedClaims(token);
 
			return true;
 
		} catch (JwtException | IllegalArgumentException ex) {
			return false;
		}
	}
}

package com.nova.banking.auth.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.nova.banking.auth.dto.AuthResponse;
import com.nova.banking.auth.dto.LoginRequest;
import com.nova.banking.auth.dto.RefreshRequest;
import com.nova.banking.auth.dto.RegisterRequest;
import com.nova.banking.auth.entity.RefreshToken;
import com.nova.banking.auth.entity.User;
import com.nova.banking.auth.entity.UserSession;
import com.nova.banking.auth.repository.RefreshTokenRepository;
import com.nova.banking.auth.repository.UserRepository;
import com.nova.banking.auth.repository.UserSessionRepository;
import com.nova.banking.auth.security.JwtUtil;

import io.jsonwebtoken.Claims;

@Service
public class AuthServiceImpl implements IAuthService {

	private static final long ACCESS_SECONDS = 180000;
	private static final long REFRESH_SECONDS = 604800;

	private final UserRepository userRepository;
	private final UserSessionRepository sessionRepository;
	private final RefreshTokenRepository refreshRepository;
	private final JwtUtil jwtUtil;
	private final PasswordEncoder passwordEncoder;

	private final SecureRandom secureRandom = new SecureRandom();

	public AuthServiceImpl(UserRepository userRepository, UserSessionRepository sessionRepository,
			RefreshTokenRepository refreshRepository, JwtUtil jwtUtil, PasswordEncoder passwordEncoder) {
		super();
		this.userRepository = userRepository;
		this.sessionRepository = sessionRepository;
		this.refreshRepository = refreshRepository;
		this.jwtUtil = jwtUtil;
		this.passwordEncoder = passwordEncoder;
	}

	// ---------------------------------
	// REGISTER
	// ---------------------------------

	@Override
	@Transactional
	public Long register(RegisterRequest request) {

		String email = request.email().trim().toLowerCase(Locale.ROOT);

		if (userRepository.existsByEmailIgnoreCase(email)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
		}

		User user = new User();

		user.setEmail(email);
		user.setName(request.name());
		user.setPassword(passwordEncoder.encode(request.password()));

		user.role = "CUSTOMER";
		user.active = true;
		return userRepository.save(user).getId();
	}

	// ---------------------------------
	// LOGIN
	// ---------------------------------

	@Override
	@Transactional
	public AuthResponse login(LoginRequest request) {

		User user = userRepository.findByEmailIgnoreCase(request.email())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));

		if (!user.active || !passwordEncoder.matches(request.password(), user.getPassword())) {

			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
		}

		return createTokens(user);
	}

	private AuthResponse createTokens(User user) {

		String tokenId = jwtUtil.generateTokenId();

		String accessToken = jwtUtil.generateToken(user.getEmail(), user.getRole(), tokenId);

		UserSession session = new UserSession();

		session.user = user;
		session.tokenId = tokenId;
		session.expiresAt = Instant.now().plusSeconds(ACCESS_SECONDS);
		session.revoked = false;

		sessionRepository.save(session);

		byte[] randomBytes = new byte[32];
		secureRandom.nextBytes(randomBytes);

		String rawRefreshToken = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);

		RefreshToken refreshToken = new RefreshToken();

		refreshToken.user = user;
		refreshToken.tokenHash = hashToken(rawRefreshToken);
		refreshToken.expiresAt = Instant.now().plusSeconds(REFRESH_SECONDS);
		refreshToken.revoked = false;

		refreshRepository.save(refreshToken);

		return new AuthResponse(accessToken, rawRefreshToken, "Bearer", ACCESS_SECONDS);
	}

	// ---------------------------------
	// REFRESH TOKEN ROTATION
	// ---------------------------------

	@Override
	@Transactional
	public AuthResponse refreshToken(RefreshRequest request) {

		String hash = hashToken(request.refreshToken().trim());

		RefreshToken storedToken = refreshRepository.findForUpdate(hash)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid refresh token"));

		if (storedToken.revoked || !storedToken.expiresAt.isAfter(Instant.now())) {

			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token expired or revoked");
		}

		User user = storedToken.user;

		if (!user.active) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User account disabled");
		}

		// Invalidate the previously used refresh token.
		storedToken.revoked = true;
		refreshRepository.save(storedToken);

		// Generate a new access/refresh token pair.
		return createTokens(user);
	}

	// ---------------------------------
	// LOGOUT CURRENT ACCESS SESSION
	// ---------------------------------
	/*
	 * @Override
	 * 
	 * @Transactional public void logout(String accessToken) {
	 * 
	 * Claims claims = jwtUtil.validateToken(accessToken);
	 * 
	 * String tokenId = claims.getId();
	 * 
	 * sessionRepository.revokeByTokenId(tokenId);
	 * 
	 * // This schema does not link refresh tokens to // individual sessions. Revoke
	 * all user refresh // tokens to prevent further refresh after logout. Long
	 * userId = Long.valueOf(claims.getSubject());
	 * 
	 * refreshRepository.revokeAllByUserId(userId); }
	 */
	// ---------------------------------
	// LOGOUT ALL DEVICES
	// ---------------------------------

	@Override
	@Transactional
	public void logoutAllDevices(String accessToken) {

		Claims claims = jwtUtil.validateToken(accessToken);

		Long userId = resolveUserId(claims);

		sessionRepository.revokeAllByUserId(userId);

		refreshRepository.revokeAllByUserId(userId);
	}

	// GET ACTIVE SESSIONS
	// ---------------------------------

	@Override
	@Transactional(readOnly = true)
	public List<String> getActiveSessions(String accessToken) {

		Claims claims = jwtUtil.validateToken(accessToken);

		Long userId = resolveUserId(claims);

		return sessionRepository.findByUser_IdAndRevokedFalseAndExpiresAtAfter(userId, Instant.now()).stream()
				.map(session -> session.tokenId).toList();
	}

	// ---------------------------------
	// HASH REFRESH TOKEN
	// ---------------------------------

	// JWT subject is the user's email
	private Long resolveUserId(Claims claims) {

		return userRepository.findByEmailIgnoreCase(claims.getSubject())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid token")).getId();
	}

	private String hashToken(String rawToken) {

		try {
			MessageDigest digest = MessageDigest.getInstance("SHA-256");

			byte[] hash = digest.digest(rawToken.getBytes(StandardCharsets.UTF_8));

			return HexFormat.of().formatHex(hash);

		} catch (Exception exception) {
			throw new IllegalStateException("Unable to hash refresh token", exception);
		}
	}
	@Transactional(readOnly = true)
	public Map<String, Object> getCurrentUser(String accessToken) {

	    Claims claims = jwtUtil.validateToken(accessToken);

	    User user = userRepository
	            .findByEmailIgnoreCase(claims.getSubject())
	            .orElseThrow(() ->
	                    new ResponseStatusException(
	                            HttpStatus.UNAUTHORIZED,
	                            "Invalid user"
	                    ));

	    if (!user.active) {
	        throw new ResponseStatusException(
	                HttpStatus.UNAUTHORIZED,
	                "User account disabled"
	        );
	    }

	    return Map.of(
	            "userId", user.getId(),
	            "email", user.getEmail(),
	            "role", user.getRole()
	    );
	}
}

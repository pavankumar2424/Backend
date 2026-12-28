package com.nova.banking.auth.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.nova.banking.auth.entity.RefreshToken;

import jakarta.persistence.LockModeType;

public interface RefreshTokenRepository
		extends JpaRepository<RefreshToken, Long>, JpaSpecificationExecutor<RefreshToken> {

	Optional<RefreshToken> findByTokenHash(String tokenHash);

	//During refresh-token rotation, two requests must not successfully use the same refresh token simultaneously.
	//The database lock serializes access to that refresh-token row.
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("""
			SELECT r FROM RefreshToken r
			WHERE r.tokenHash = :hash
			""")
	Optional<RefreshToken> findForUpdate(@Param("hash") String hash);

	@Modifying
	@Query("""
			UPDATE RefreshToken r
			SET r.revoked = true
			WHERE r.user.id = :userId
			AND r.revoked = false
			""")
	int revokeAllByUserId(@Param("userId") Long userId);
}

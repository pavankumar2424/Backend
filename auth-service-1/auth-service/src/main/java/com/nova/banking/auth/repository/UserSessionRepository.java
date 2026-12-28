package com.nova.banking.auth.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.nova.banking.auth.entity.UserSession;

public interface UserSessionRepository extends JpaRepository<UserSession, Long> {
	
	Optional<UserSession> findByTokenId(String tokenId);

    List<UserSession> findByUser_Id(Long userId);

    List<UserSession> findByUser_IdAndRevokedFalseAndExpiresAtAfter(Long userId,Instant now);

    boolean existsByTokenIdAndRevokedFalseAndExpiresAtAfter(
        String tokenId,
        Instant now
    );

    @Modifying
    @Query("""
        UPDATE UserSession s
        SET s.revoked = true
        WHERE s.tokenId = :tokenId
        """)
    int revokeByTokenId(
        @Param("tokenId") String tokenId
    );

    @Modifying
    @Query("""
        UPDATE UserSession s
        SET s.revoked = true
        WHERE s.user.id = :userId
        AND s.revoked = false
        """)
    int revokeAllByUserId(
        @Param("userId") Long userId
    );
}

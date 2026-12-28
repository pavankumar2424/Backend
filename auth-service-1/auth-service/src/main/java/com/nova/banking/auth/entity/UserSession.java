package com.nova.banking.auth.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "user_sessions")
@Data
public class UserSession {
	
	
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "user_id",
        nullable = false,
        foreignKey = @ForeignKey(
            name = "fk_session_user"
        )
    )
    public User user;

    @Column(nullable = false, unique = true)
    public String tokenId;

    @Column(nullable = false)
    public Instant expiresAt;

    @Column(nullable = false)
    public boolean revoked = false;
}

package bank.kyc.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "kyc_verification_history")
public class KycHistory {
    @Id @Column(length = 36) public String id;
    @Column(name = "application_id", nullable = false, length = 36) public String applicationId;
    @Column(name = "reviewer_id", nullable = false, length = 64) public String reviewerId;
    @Column(nullable = false, length = 16) public String action;
    @Column(length = 500) public String reason;
    @Column(name = "created_at", nullable = false) public Instant createdAt;
    protected KycHistory() {}
    public KycHistory(String id, String applicationId, String reviewerId, String action, String reason) {
        this.id = id;
        this.applicationId = applicationId;
        this.reviewerId = reviewerId;
        this.action = action;
        this.reason = reason;
        this.createdAt = Instant.now();
    }
}
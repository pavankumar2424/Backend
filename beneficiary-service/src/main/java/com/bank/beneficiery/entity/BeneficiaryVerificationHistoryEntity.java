package com.bank.beneficiery.entity;

import java.time.Instant;
import java.util.UUID;

import com.bank.beneficiery.enums.BeneficiaryStatus;

import jakarta.persistence.*;

@Entity
@Table(name = "beneficiary_verification_records")
public class BeneficiaryVerificationHistoryEntity {

    @Id
    @Column(name = "history_id", length = 36)
    private String historyId;

    @Column(name = "beneficiary_id", nullable = false)
    private String beneficiaryId;

    @Enumerated(EnumType.STRING)
    @Column(name = "old_status", nullable = false)
    private BeneficiaryStatus oldStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "new_status", nullable = false)
    private BeneficiaryStatus newStatus;

    @Column(name = "reason")
    private String reason;

    @Column(name = "verified_at", nullable = false)
    private Instant verifiedAt;
    
    public String getVerifiedBy() {
		return verifiedBy;
	}

	public void setVerifiedBy(String verifiedBy) {
		this.verifiedBy = verifiedBy;
	}

	@Column(name = "verified_by", nullable = false)
    private String verifiedBy;

    public BeneficiaryVerificationHistoryEntity() {
    }

    @PrePersist
    public void onCreate() {
        if (historyId == null) {
            historyId = UUID.randomUUID().toString();
        }

        if (verifiedAt == null) {
            verifiedAt = Instant.now();
        }
    }

	public String getHistoryId() {
		return historyId;
	}

	public void setHistoryId(String historyId) {
		this.historyId = historyId;
	}

	public String getBeneficiaryId() {
		return beneficiaryId;
	}

	public void setBeneficiaryId(String beneficiaryId) {
		this.beneficiaryId = beneficiaryId;
	}

	public BeneficiaryStatus getOldStatus() {
		return oldStatus;
	}

	public void setOldStatus(BeneficiaryStatus oldStatus) {
		this.oldStatus = oldStatus;
	}

	public BeneficiaryStatus getNewStatus() {
		return newStatus;
	}

	public void setNewStatus(BeneficiaryStatus newStatus) {
		this.newStatus = newStatus;
	}

	public String getReason() {
		return reason;
	}

	public void setReason(String reason) {
		this.reason = reason;
	}

	public Instant getVerifiedAt() {
		return verifiedAt;
	}

	public void setVerifiedAt(Instant verifiedAt) {
		this.verifiedAt = verifiedAt;
	}

    
}
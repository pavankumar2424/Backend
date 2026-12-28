package com.bank.beneficiery.entity;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import com.bank.beneficiery.enums.BeneficiaryStatus;

import jakarta.persistence.*;

@Entity
@Table(name = "beneficiaries_records")
public class BeneficiaryEntity {

    @Id
    @Column(name = "beneficiary_id", length = 36)
    private String beneficiaryId;

    @Column(name = "customer_id", nullable = false)
    private String customerId;

    @Column(name = "beneficiary_name", nullable = false)
    private String beneficiaryName;

    @Column(name = "account_number", nullable = false)
    private String accountNumber;

    @Column(name = "bank_name", nullable = false)
    private String bankName;

    @Column(name = "ifsc_code", nullable = false, length = 11)
    private String ifscCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private BeneficiaryStatus status;

    @Column(name = "cooling_period_end")
    private Instant coolingPeriodEnd;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;
    
    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    @PrePersist
    public void onCreate() {

        if (beneficiaryId == null) {
            beneficiaryId = UUID.randomUUID().toString();
        }

        if (status == null) {
            status = BeneficiaryStatus.PENDING;
        }

        if (createdAt == null) {
            createdAt = Instant.now();
        }

        if (coolingPeriodEnd == null) {
            coolingPeriodEnd = createdAt.plus(
                    24, ChronoUnit.HOURS);
        }

        updatedAt = createdAt;
    }

    @PreUpdate
    public void onUpdate() {
        updatedAt = Instant.now();
    }

    public BeneficiaryEntity() {
    }

	public String getBeneficiaryId() {
		return beneficiaryId;
	}

	public void setBeneficiaryId(String beneficiaryId) {
		this.beneficiaryId = beneficiaryId;
	}

	public String getCustomerId() {
		return customerId;
	}

	public void setCustomerId(String customerId) {
		this.customerId = customerId;
	}

	public String getBeneficiaryName() {
		return beneficiaryName;
	}

	public void setBeneficiaryName(String beneficiaryName) {
		this.beneficiaryName = beneficiaryName;
	}

	public String getAccountNumber() {
		return accountNumber;
	}

	public void setAccountNumber(String accountNumber) {
		this.accountNumber = accountNumber;
	}

	public String getBankName() {
		return bankName;
	}

	public void setBankName(String bankName) {
		this.bankName = bankName;
	}

	public String getIfscCode() {
		return ifscCode;
	}

	public void setIfscCode(String ifscCode) {
		this.ifscCode = ifscCode;
	}

	public BeneficiaryStatus getStatus() {
		return status;
	}

	public void setStatus(BeneficiaryStatus status) {
		this.status = status;
	}

	public Instant getCoolingPeriodEnd() {
		return coolingPeriodEnd;
	}

	public void setCoolingPeriodEnd(Instant coolingPeriodEnd) {
		this.coolingPeriodEnd = coolingPeriodEnd;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Instant createdAt) {
		this.createdAt = createdAt;
	}

	public Instant getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(Instant updatedAt) {
		this.updatedAt = updatedAt;
	}

	public Long getVersion() {
		return version;
	}

	public void setVersion(Long version) {
		this.version = version;
	}

    
}
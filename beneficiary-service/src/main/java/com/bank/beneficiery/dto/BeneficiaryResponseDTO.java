package com.bank.beneficiery.dto;

import java.time.Instant;

import com.bank.beneficiery.enums.BeneficiaryStatus;


public class BeneficiaryResponseDTO {

    private String beneficiaryId;

    private String beneficiaryName;

    private String maskedAccountNumber;

    private String bankName;

    private String ifscCode;

    private BeneficiaryStatus status;

    private Instant coolingPeriodEnd;

    private boolean eligibleForTransfer;

    private Instant createdAt;

    public BeneficiaryResponseDTO() {
    }

    public String getBeneficiaryId() {
        return beneficiaryId;
    }

    public void setBeneficiaryId(String beneficiaryId) {
        this.beneficiaryId = beneficiaryId;
    }

    public String getBeneficiaryName() {
        return beneficiaryName;
    }

    public void setBeneficiaryName(String beneficiaryName) {
        this.beneficiaryName = beneficiaryName;
    }

    public String getMaskedAccountNumber() {
        return maskedAccountNumber;
    }

    public void setMaskedAccountNumber(String maskedAccountNumber) {
        this.maskedAccountNumber = maskedAccountNumber;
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

    public boolean isEligibleForTransfer() {
        return eligibleForTransfer;
    }

    public void setEligibleForTransfer(boolean eligibleForTransfer) {
        this.eligibleForTransfer = eligibleForTransfer;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
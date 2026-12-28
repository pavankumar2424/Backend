package com.bank.transactions.dto;

public class BeneficiaryEligibilityResponseDTO {

    private String beneficiaryId;
    private boolean eligibleForTransfer;

    public BeneficiaryEligibilityResponseDTO() {
    }

    public String getBeneficiaryId() {
        return beneficiaryId;
    }

    public void setBeneficiaryId(String beneficiaryId) {
        this.beneficiaryId = beneficiaryId;
    }

    public boolean isEligibleForTransfer() {
        return eligibleForTransfer;
    }

    public void setEligibleForTransfer(boolean eligibleForTransfer) {
        this.eligibleForTransfer = eligibleForTransfer;
    }
}
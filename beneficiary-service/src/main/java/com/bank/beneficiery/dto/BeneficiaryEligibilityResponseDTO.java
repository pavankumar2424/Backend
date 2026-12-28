package com.bank.beneficiery.dto;

public class BeneficiaryEligibilityResponseDTO {

    private String beneficiaryId;
    private boolean eligibleForTransfer;

    public BeneficiaryEligibilityResponseDTO() {
    }

    public BeneficiaryEligibilityResponseDTO(
            String beneficiaryId,
            boolean eligibleForTransfer) {

        this.beneficiaryId = beneficiaryId;
        this.eligibleForTransfer = eligibleForTransfer;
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
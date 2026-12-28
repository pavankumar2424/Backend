package com.bank.transactions.dto;

public class KycEligibilityResponseDTO {

    private String customerId;
    private boolean approved;

    public KycEligibilityResponseDTO() {
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public boolean isApproved() {
        return approved;
    }

    public void setApproved(boolean approved) {
        this.approved = approved;
    }
}
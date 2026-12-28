package com.bank.beneficiery.dto;

import com.bank.beneficiery.enums.BeneficiaryStatus;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class BeneficiaryVerificationRequestDTO {

    @NotNull(message = "Verification status is required")
    private BeneficiaryStatus status;

    @Size(max = 255)
    private String reason;

    public BeneficiaryVerificationRequestDTO() {
    }

    public BeneficiaryStatus getStatus() {
        return status;
    }

    public void setStatus(BeneficiaryStatus status) {
        this.status = status;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}

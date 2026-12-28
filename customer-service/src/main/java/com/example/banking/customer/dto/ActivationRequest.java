package com.example.banking.customer.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record ActivationRequest(
        @NotNull
        @Pattern(regexp = "LOW|MEDIUM")
        String riskLevel
) {}
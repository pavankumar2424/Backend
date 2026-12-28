package com.bank.transactions.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import com.bank.transactions.config.FeignClientConfig;
import com.bank.transactions.dto.KycEligibilityResponseDTO;

@FeignClient(
    name = "kyc-service",
    configuration = FeignClientConfig.class
)
public interface KycServiceClient {

    @GetMapping("/api/kyc/eligibility/me")
    KycEligibilityResponseDTO checkEligibility();
}
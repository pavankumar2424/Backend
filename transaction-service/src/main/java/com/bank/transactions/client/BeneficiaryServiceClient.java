package com.bank.transactions.client;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.bank.transactions.config.FeignClientConfig;
import com.bank.transactions.dto.BeneficiaryEligibilityResponseDTO;

import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(
	    name = "beneficiary-service",
	    configuration = FeignClientConfig.class
	)
public interface BeneficiaryServiceClient {

    @GetMapping("/api/beneficiaries/{beneficiaryId}/eligibility")
    BeneficiaryEligibilityResponseDTO checkEligibility(
            @PathVariable("beneficiaryId") String beneficiaryId);
}
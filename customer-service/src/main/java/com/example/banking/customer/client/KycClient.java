package com.example.banking.customer.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(
    name = "kyc-service",
    contextId = "customerKycClient",
    fallbackFactory = KycFallbackFactory.class
)
public interface KycClient {

	@GetMapping("/api/kyc/eligibility/me")
	EligibilityResponse eligibility(
	    @RequestHeader("Authorization") String bearer
	);

    record EligibilityResponse(
        String customerId,
        boolean approved
    ) {}
}
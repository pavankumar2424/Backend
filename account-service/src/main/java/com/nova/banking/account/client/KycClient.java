package com.nova.banking.account.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(
    name = "kyc-service",
    contextId = "accountKycClient",
    fallbackFactory = KycFallbackFactory.class
)
public interface KycClient {

    @GetMapping("/internal/kyc/customers/{customerId}/eligibility")
    EligibilityResponse eligibility(
        @PathVariable("customerId") String customerId,
        @RequestHeader("X-Internal-Secret") String internalSecret
    );

    record EligibilityResponse(
        String customerId,
        boolean approved
    ) {}
}
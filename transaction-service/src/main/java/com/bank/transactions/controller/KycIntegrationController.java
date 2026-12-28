package com.bank.transactions.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import com.bank.transactions.client.KycServiceClient;
import com.bank.transactions.dto.KycEligibilityResponseDTO;

@RestController
@RequestMapping("/api/transactions/integration/kyc")
public class KycIntegrationController {

    private final KycServiceClient kycServiceClient;

    public KycIntegrationController(
            KycServiceClient kycServiceClient) {
        this.kycServiceClient = kycServiceClient;
    }

    @GetMapping("/eligibility")
    public ResponseEntity<KycEligibilityResponseDTO> checkEligibility(
            @AuthenticationPrincipal Jwt jwt) {

        String customerId = jwt.getSubject();

        KycEligibilityResponseDTO response =
        		kycServiceClient.checkEligibility();

        return ResponseEntity.ok(response);
    }
}
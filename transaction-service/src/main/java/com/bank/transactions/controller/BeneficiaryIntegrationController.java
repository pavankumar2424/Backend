package com.bank.transactions.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.bank.transactions.dto.BeneficiaryEligibilityResponseDTO;
import com.bank.transactions.services.BeneficiaryIntegrationService;

@RestController
@RequestMapping("/api/transactions/integration")
public class BeneficiaryIntegrationController {

    private final BeneficiaryIntegrationService integrationService;

    public BeneficiaryIntegrationController(
            BeneficiaryIntegrationService integrationService) {

        this.integrationService = integrationService;
    }

    @GetMapping("/beneficiaries/{beneficiaryId}/eligibility")
    public ResponseEntity<BeneficiaryEligibilityResponseDTO>
            checkBeneficiaryEligibility(
                    @PathVariable String beneficiaryId) {

        BeneficiaryEligibilityResponseDTO response =
                integrationService.checkEligibility(beneficiaryId);

        return ResponseEntity.ok(response);
    }
}
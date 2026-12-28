package com.bank.beneficiery.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import com.bank.beneficiery.dto.BeneficiaryEligibilityResponseDTO;
import com.bank.beneficiery.service.BeneficiaryEligibilityService;

@RestController
@RequestMapping("/api/beneficiaries")
public class BeneficiaryEligibilityController {

    private final BeneficiaryEligibilityService eligibilityService;

    public BeneficiaryEligibilityController(
            BeneficiaryEligibilityService eligibilityService) {

        this.eligibilityService = eligibilityService;
    }

    @GetMapping("/{beneficiaryId}/eligibility")
    public ResponseEntity<BeneficiaryEligibilityResponseDTO>
            checkEligibility(
                    @PathVariable String beneficiaryId,
                    @AuthenticationPrincipal Jwt jwt) {

        String customerId = jwt.getSubject();

        boolean eligible = eligibilityService.isEligibleForTransfer(
                beneficiaryId,
                customerId);

        return ResponseEntity.ok(
                new BeneficiaryEligibilityResponseDTO(
                        beneficiaryId,
                        eligible));
    }
}
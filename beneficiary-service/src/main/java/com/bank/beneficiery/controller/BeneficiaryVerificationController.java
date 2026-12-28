package com.bank.beneficiery.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.bank.beneficiery.dto.BeneficiaryVerificationRequestDTO;
import com.bank.beneficiery.service.BeneficiaryVerificationService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/beneficiaries")
public class BeneficiaryVerificationController {

    private final BeneficiaryVerificationService verificationService;

    public BeneficiaryVerificationController(
            BeneficiaryVerificationService verificationService) {

        this.verificationService = verificationService;
    }

    @PatchMapping("/{beneficiaryId}/verify")
    public ResponseEntity<Void> verifyBeneficiary(
            @PathVariable String beneficiaryId,
            @Valid @RequestBody BeneficiaryVerificationRequestDTO request,
            @AuthenticationPrincipal Jwt jwt) {

        verificationService.verifyBeneficiary(
                beneficiaryId,
                request.getStatus(),
                request.getReason(),
                jwt.getSubject()
        );

        return ResponseEntity.noContent().build();
    }
}
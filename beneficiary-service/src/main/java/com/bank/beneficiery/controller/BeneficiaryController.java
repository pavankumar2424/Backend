package com.bank.beneficiery.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.bank.beneficiery.dto.BeneficiaryRequestDTO;
import com.bank.beneficiery.dto.BeneficiaryResponseDTO;
import com.bank.beneficiery.service.BeneficiaryService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/beneficiaries")
public class BeneficiaryController {

    private final BeneficiaryService beneficiaryService;

    public BeneficiaryController(
            BeneficiaryService beneficiaryService) {
        this.beneficiaryService = beneficiaryService;
    }

    

    @PostMapping
    public ResponseEntity<BeneficiaryResponseDTO> addBeneficiary(
            @Valid @RequestBody BeneficiaryRequestDTO request,
            @AuthenticationPrincipal Jwt jwt) {

        String customerId = jwt.getSubject();

        BeneficiaryResponseDTO response =
                beneficiaryService.addBeneficiary(request, customerId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<List<BeneficiaryResponseDTO>> getBeneficiaries(
            @AuthenticationPrincipal Jwt jwt) {

        String customerId = jwt.getSubject();

        return ResponseEntity.ok(
                beneficiaryService.getBeneficiaries(customerId));
    }

    @DeleteMapping("/{beneficiaryId}")
    public ResponseEntity<Void> deactivateBeneficiary(
            @PathVariable String beneficiaryId,
            @AuthenticationPrincipal Jwt jwt) {

        String customerId = jwt.getSubject();

        beneficiaryService.deactivateBeneficiary(
                beneficiaryId, customerId);

        return ResponseEntity.noContent().build();
    }
}
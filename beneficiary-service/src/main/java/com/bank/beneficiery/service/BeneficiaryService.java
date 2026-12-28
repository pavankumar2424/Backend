package com.bank.beneficiery.service;

import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bank.beneficiery.dto.BeneficiaryRequestDTO;
import com.bank.beneficiery.dto.BeneficiaryResponseDTO;
import com.bank.beneficiery.entity.BeneficiaryEntity;
import com.bank.beneficiery.enums.BeneficiaryStatus;
import com.bank.beneficiery.exception.DuplicateBeneficiaryException;
import com.bank.beneficiery.repository.BeneficiaryRepository;



@Service
public class BeneficiaryService {

    private final BeneficiaryRepository beneficiaryRepository;

    public BeneficiaryService(
            BeneficiaryRepository beneficiaryRepository) {
        this.beneficiaryRepository = beneficiaryRepository;
    }

    // Add a new beneficiary
    @Transactional
    public BeneficiaryResponseDTO addBeneficiary(
            BeneficiaryRequestDTO request,
            String customerId) {

        boolean exists = beneficiaryRepository
                .existsByCustomerIdAndAccountNumberAndIfscCodeAndStatusNot(
                        customerId,
                        request.getAccountNumber(),
                        request.getIfscCode(),
                        BeneficiaryStatus.DEACTIVATED
                );

        if (exists) {
            throw new DuplicateBeneficiaryException(
                    "Beneficiary already exists");
        }
        BeneficiaryEntity beneficiary = new BeneficiaryEntity();

        beneficiary.setCustomerId(customerId);
        beneficiary.setBeneficiaryName(request.getBeneficiaryName());
        beneficiary.setAccountNumber(request.getAccountNumber());
        beneficiary.setBankName(request.getBankName());
        beneficiary.setIfscCode(request.getIfscCode());
        beneficiary.setStatus(BeneficiaryStatus.PENDING);

        BeneficiaryEntity saved =
                beneficiaryRepository.save(beneficiary);

        return mapToResponse(saved);
    }

    // Get beneficiaries belonging to a customer
    @Transactional(readOnly = true)
    public List<BeneficiaryResponseDTO> getBeneficiaries(
            String customerId) {

        return beneficiaryRepository.findByCustomerId(customerId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Deactivate a beneficiary
    @Transactional
    public void deactivateBeneficiary(
            String beneficiaryId,
            String customerId) {

        BeneficiaryEntity beneficiary = beneficiaryRepository
                .findByBeneficiaryIdAndCustomerId(
                        beneficiaryId, customerId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Beneficiary not found"));

        beneficiary.setStatus(BeneficiaryStatus.DEACTIVATED);
    }

    // Convert entity to safe response DTO
    private BeneficiaryResponseDTO mapToResponse(
            BeneficiaryEntity beneficiary) {

        BeneficiaryResponseDTO response =
                new BeneficiaryResponseDTO();

        response.setBeneficiaryId(
                beneficiary.getBeneficiaryId());

        response.setBeneficiaryName(
                beneficiary.getBeneficiaryName());

        response.setMaskedAccountNumber(
                maskAccountNumber(beneficiary.getAccountNumber()));

        response.setBankName(beneficiary.getBankName());
        response.setIfscCode(beneficiary.getIfscCode());
        response.setStatus(beneficiary.getStatus());

        response.setCoolingPeriodEnd(
                beneficiary.getCoolingPeriodEnd());

        response.setCreatedAt(beneficiary.getCreatedAt());

        boolean eligible =
                beneficiary.getStatus() == BeneficiaryStatus.VERIFIED
                && beneficiary.getCoolingPeriodEnd() != null
                && !Instant.now().isBefore(
                        beneficiary.getCoolingPeriodEnd());

        response.setEligibleForTransfer(eligible);

        return response;
    }

    // Display only the last four account digits
    private String maskAccountNumber(String accountNumber) {

        if (accountNumber == null || accountNumber.length() <= 4) {
            return "****";
        }

        return "*".repeat(accountNumber.length() - 4)
                + accountNumber.substring(accountNumber.length() - 4);
    }
}
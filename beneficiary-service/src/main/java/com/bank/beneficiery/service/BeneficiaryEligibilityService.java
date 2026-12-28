package com.bank.beneficiery.service;

import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bank.beneficiery.entity.BeneficiaryEntity;
import com.bank.beneficiery.enums.BeneficiaryStatus;
import com.bank.beneficiery.exception.BeneficiaryNotFoundException;
import com.bank.beneficiery.repository.BeneficiaryRepository;

@Service
public class BeneficiaryEligibilityService {

    private final BeneficiaryRepository beneficiaryRepository;

    public BeneficiaryEligibilityService(
            BeneficiaryRepository beneficiaryRepository) {

        this.beneficiaryRepository = beneficiaryRepository;
    }

    @Transactional(readOnly = true)
    public boolean isEligibleForTransfer(
            String beneficiaryId,
            String customerId) {

        BeneficiaryEntity beneficiary = beneficiaryRepository
                .findByBeneficiaryIdAndCustomerId(
                        beneficiaryId, customerId)
                .orElseThrow(() ->
                        new BeneficiaryNotFoundException(
                                "Beneficiary not found"));

        if (beneficiary.getStatus() != BeneficiaryStatus.VERIFIED) {
            return false;
        }

        Instant coolingPeriodEnd = beneficiary.getCoolingPeriodEnd();

        if (coolingPeriodEnd == null) {
            return false;
        }

        return !Instant.now().isBefore(coolingPeriodEnd);
    }
}
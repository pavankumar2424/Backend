package com.bank.beneficiery.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bank.beneficiery.entity.BeneficiaryEntity;
import com.bank.beneficiery.entity.BeneficiaryVerificationHistoryEntity;
import com.bank.beneficiery.enums.BeneficiaryStatus;
import com.bank.beneficiery.exception.BeneficiaryNotFoundException;
import com.bank.beneficiery.repository.BeneficiaryRepository;
import com.bank.beneficiery.repository.BeneficiaryVerificationHistoryRepository;
import org.springframework.security.access.prepost.PreAuthorize;
@Service
public class BeneficiaryVerificationService {

    private final BeneficiaryRepository beneficiaryRepository;

    private final BeneficiaryVerificationHistoryRepository historyRepository;

    public BeneficiaryVerificationService(
            BeneficiaryRepository beneficiaryRepository,
            BeneficiaryVerificationHistoryRepository historyRepository) {

        this.beneficiaryRepository = beneficiaryRepository;
        this.historyRepository = historyRepository;
    }
    
    @PreAuthorize("hasRole('KYC_REVIEWER')")
    @Transactional
    public void verifyBeneficiary(
            String beneficiaryId,
            BeneficiaryStatus newStatus,
            String reason,
            String reviewerEmail) {

        BeneficiaryEntity beneficiary = beneficiaryRepository
                .findById(beneficiaryId)
                .orElseThrow(() ->
                        new BeneficiaryNotFoundException(
                                "Beneficiary not found"));

        BeneficiaryStatus oldStatus = beneficiary.getStatus();

        if (oldStatus != BeneficiaryStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending beneficiaries can be verified");
        }

        if (newStatus != BeneficiaryStatus.VERIFIED
                && newStatus != BeneficiaryStatus.REJECTED) {

            throw new IllegalArgumentException(
                    "Invalid verification status");
        }

        if (newStatus == BeneficiaryStatus.REJECTED
                && (reason == null || reason.isBlank())) {

            throw new IllegalArgumentException(
                    "Rejection reason is required");
        }

        // Update beneficiary status
        beneficiary.setStatus(newStatus);

        // Create verification history
        BeneficiaryVerificationHistoryEntity history =
                new BeneficiaryVerificationHistoryEntity();

        history.setBeneficiaryId(beneficiaryId);
        history.setOldStatus(oldStatus);
        history.setNewStatus(newStatus);
        history.setReason(reason);
        history.setVerifiedBy(reviewerEmail);

        historyRepository.save(history);
    }
}
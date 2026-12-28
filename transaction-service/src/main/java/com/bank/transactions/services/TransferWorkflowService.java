package com.bank.transactions.services;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bank.transactions.dto.TransferRequestDTO;
import com.bank.transactions.dto.TransferResponseDTO;
import com.bank.transactions.dto.BeneficiaryEligibilityResponseDTO;

import com.bank.transactions.entity.IdempotencyEntity;
import com.bank.transactions.entity.TransactionEntity;

import com.bank.transactions.enums.TransactionStatus;

import com.bank.transactions.exception.IdempotencyConflictException;
import com.bank.transactions.exception.BeneficiaryNotEligibleException;
import com.bank.transactions.exception.KycNotApprovedException;

import com.bank.transactions.repository.TransactionRepository;

@Service
public class TransferWorkflowService {

    private final IdempotencyService idempotencyService;

    private final TransactionRepository transactionRepository;

    private final BeneficiaryIntegrationService beneficiaryIntegrationService;

    private final KycIntegrationService kycIntegrationService;

    public TransferWorkflowService(
            IdempotencyService idempotencyService,
            TransactionRepository transactionRepository,
            BeneficiaryIntegrationService beneficiaryIntegrationService,
            KycIntegrationService kycIntegrationService) {

        this.idempotencyService = idempotencyService;
        this.transactionRepository = transactionRepository;
        this.beneficiaryIntegrationService = beneficiaryIntegrationService;
        this.kycIntegrationService = kycIntegrationService;
    }

    @Transactional
    public TransferResponseDTO initiateTransfer(
            TransferRequestDTO request,
            String idempotencyKey,
            String customerId) {

        // Step 1: Validate idempotency key
        if (idempotencyKey == null || idempotencyKey.isBlank()) {

            throw new IllegalArgumentException(
                    "Idempotency-Key is required");
        }

        // Step 2: Generate request hash
        String requestHash =
                idempotencyService.generateRequestHash(request);

        // Step 3: Check existing idempotency record
        var existingRecord =
                idempotencyService.findExistingRequest(
                        customerId,
                        idempotencyKey);

        if (existingRecord.isPresent()) {

            IdempotencyEntity existing = existingRecord.get();

            if (idempotencyService.isRequestConflict(
                    existing, requestHash)) {

                throw new IdempotencyConflictException(
                        "Idempotency key already used with different request data");
            }

            if (existing.getTransactionId() == null) {

                throw new IdempotencyConflictException(
                        "Transfer request is still being processed");
            }

            TransactionEntity transaction =
                    transactionRepository.findById(
                            existing.getTransactionId())
                    .orElseThrow(() ->
                            new IllegalStateException(
                                    "Referenced transaction not found"));

            return buildResponse(transaction);
        }

        // Step 4: Validate customer KYC
        boolean kycApproved =
                kycIntegrationService.isKycApproved(customerId);

        if (!kycApproved) {

            throw new KycNotApprovedException(
                    "Customer KYC is not approved");
        }

        // Step 5: Validate beneficiary eligibility
        BeneficiaryEligibilityResponseDTO eligibility =
                beneficiaryIntegrationService.checkEligibility(
                        request.getBeneficiaryId());

        if (eligibility == null ||
                !eligibility.isEligibleForTransfer()) {

            throw new BeneficiaryNotEligibleException(
                    "Beneficiary is not verified or cooling period is active");
        }

        // Step 6: Create transaction
        TransactionEntity transaction = new TransactionEntity();

        transaction.setTransactionId(
                UUID.randomUUID().toString());

        transaction.setReference(
                "TXN-" + UUID.randomUUID());

        transaction.setSourceAccountId(
                request.getSourceAccountId());

        transaction.setAmount(
                request.getAmount());

        transaction.setCurrency(
                request.getCurrency());

        transaction.setStatus(
                TransactionStatus.RECEIVED);

        // Step 7: Save transaction
        TransactionEntity savedTransaction =
                transactionRepository.save(transaction);

        // Step 8: Save idempotency record
        IdempotencyEntity record =
                idempotencyService.saveIdempotencyRecord(
                        customerId,
                        idempotencyKey,
                        requestHash);

        record.setTransactionId(
                savedTransaction.getTransactionId());

        // Step 9: Return response
        return buildResponse(savedTransaction);
    }

    private TransferResponseDTO buildResponse(
            TransactionEntity transaction) {

        TransferResponseDTO response = new TransferResponseDTO();

        response.setTransactionId(
                transaction.getTransactionId());

        response.setReference(
                transaction.getReference());

        response.setSourceAccountId(
                transaction.getSourceAccountId());

        response.setDestinationAccountId(
                transaction.getDestinationAccountId());

        response.setAmount(
                transaction.getAmount());

        response.setCurrency(
                transaction.getCurrency());

        response.setStatus(
                transaction.getStatus().name());

        response.setCreatedAt(
                transaction.getCreatedAt());

        return response;
    }
}
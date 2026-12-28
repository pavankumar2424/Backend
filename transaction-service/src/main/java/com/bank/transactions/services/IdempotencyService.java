package com.bank.transactions.services;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.bank.transactions.dto.TransferRequestDTO;
import com.bank.transactions.entity.IdempotencyEntity;
import com.bank.transactions.repository.IdempotencyRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DataIntegrityViolationException;

@Service
public class IdempotencyService {

    private final IdempotencyRepository idempotencyRepository;

    public IdempotencyService(
            IdempotencyRepository idempotencyRepository) {
        this.idempotencyRepository = idempotencyRepository;
    }

    // Generate SHA-256 hash for transfer request
    public String generateRequestHash(TransferRequestDTO request) {

        String requestData = String.join("|",
                request.getSourceAccountId(),
                request.getBeneficiaryId(),
                request.getAmount().stripTrailingZeros().toPlainString(),
                request.getCurrency(),
                request.getRemarks() == null ? "" : request.getRemarks()
        );

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    requestData.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(
                    "SHA-256 algorithm is unavailable", e);
        }
    }
    
    @Transactional
    public IdempotencyEntity saveIdempotencyRecord(
            String customerId,
            String idempotencyKey,
            String requestHash) {

        IdempotencyEntity record = new IdempotencyEntity();

        record.setCustomerId(customerId);
        record.setIdempotencyKey(idempotencyKey);
        record.setRequestHash(requestHash);

        return idempotencyRepository.saveAndFlush(record);
    }

    // Find an existing idempotency record
    public Optional<IdempotencyEntity> findExistingRequest(
            String customerId,
            String idempotencyKey) {

        return idempotencyRepository
                .findByCustomerIdAndIdempotencyKey(
                        customerId, idempotencyKey);
    }

    // Check whether the same key has different request data
    public boolean isRequestConflict(
            IdempotencyEntity existing,
            String requestHash) {

        return !existing.getRequestHash().equals(requestHash);
    }
}
package com.bank.transactions.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bank.transactions.entity.TransactionEntity;
import com.bank.transactions.enums.TransactionStatus;
import com.bank.transactions.exception.TransactionNotFoundException;
import com.bank.transactions.repository.TransactionRepository;

@Service
public class TransactionStatusService {

    private final TransactionRepository transactionRepository;

    public TransactionStatusService(
            TransactionRepository transactionRepository) {

        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public TransactionEntity updateTransactionStatus(
            String transactionId,
            TransactionStatus newStatus) {

        TransactionEntity transaction =
                transactionRepository.findById(transactionId)
                .orElseThrow(() ->
                        new TransactionNotFoundException(
                                "Transaction not found: " + transactionId));

        TransactionStatus currentStatus = transaction.getStatus();

        if (!isValidTransition(currentStatus, newStatus)) {
            throw new IllegalStateException(
                    "Invalid transaction status transition: "
                            + currentStatus + " -> " + newStatus);
        }

        transaction.setStatus(newStatus);

        return transactionRepository.save(transaction);
    }

    private boolean isValidTransition(
            TransactionStatus current,
            TransactionStatus next) {

        return switch (current) {

            case RECEIVED ->
                    next == TransactionStatus.VALIDATING;

            case VALIDATING ->
                    next == TransactionStatus.PROCESSING
                    || next == TransactionStatus.REJECTED;

            case PROCESSING ->
                    next == TransactionStatus.SUCCEEDED
                    || next == TransactionStatus.FAILED
                    || next == TransactionStatus.UNKNOWN;

            case UNKNOWN ->
                    next == TransactionStatus.SUCCEEDED
                    || next == TransactionStatus.FAILED;

            case SUCCEEDED, FAILED, REJECTED -> false;
        };
    }
}
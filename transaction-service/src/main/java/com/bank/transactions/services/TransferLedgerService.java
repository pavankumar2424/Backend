package com.bank.transactions.services;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bank.transactions.entity.LedgerEntryEntity;
import com.bank.transactions.entity.TransactionEntity;
import com.bank.transactions.enums.TransactionStatus;
import com.bank.transactions.exception.TransactionNotFoundException;
import com.bank.transactions.repository.TransactionRepository;

@Service
public class TransferLedgerService {

    private final TransactionRepository transactionRepository;
    private final LedgerPostingService ledgerPostingService;

    public TransferLedgerService(
            TransactionRepository transactionRepository,
            LedgerPostingService ledgerPostingService) {

        this.transactionRepository = transactionRepository;
        this.ledgerPostingService = ledgerPostingService;
    }

    @Transactional
    public List<LedgerEntryEntity> postTransferLedger(
            String transactionId) {

        TransactionEntity transaction =
                transactionRepository.findById(transactionId)
                        .orElseThrow(() ->
                                new TransactionNotFoundException(
                                        "Transaction not found: "
                                                + transactionId));

        if (transaction.getStatus()
                != TransactionStatus.PROCESSING) {

            throw new IllegalStateException(
                    "Transaction is not ready for ledger posting");
        }

        if (transaction.getDestinationAccountId() == null
                || transaction.getDestinationAccountId().isBlank()) {

            throw new IllegalStateException(
                    "Destination account is not resolved");
        }

        return ledgerPostingService.postLedgerEntries(
                transaction.getTransactionId(),
                transaction.getSourceAccountId(),
                transaction.getDestinationAccountId(),
                transaction.getAmount(),
                transaction.getCurrency());
    }
}
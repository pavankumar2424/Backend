package com.bank.transactions.services;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bank.transactions.entity.LedgerEntryEntity;
import com.bank.transactions.enums.LedgerEntryType;
import com.bank.transactions.repository.LedgerEntryRepository;
import com.bank.transactions.exception.LedgerPostingException;


@Service
public class LedgerPostingService {

    private final LedgerEntryRepository ledgerEntryRepository;

    public LedgerPostingService(
            LedgerEntryRepository ledgerEntryRepository) {
        this.ledgerEntryRepository = ledgerEntryRepository;
    }

    @Transactional
    public List<LedgerEntryEntity> postLedgerEntries(
            String transactionId,
            String sourceAccountId,
            String destinationAccountId,
            BigDecimal amount,
            String currency) {

        if (transactionId == null || transactionId.isBlank()
                || sourceAccountId == null || sourceAccountId.isBlank()
                || destinationAccountId == null || destinationAccountId.isBlank()
                || sourceAccountId.equals(destinationAccountId)
                || currency == null || !currency.matches("[A-Z]{3}")
                || amount == null || amount.signum() <= 0
                || amount.scale() > 4) {

            throw new IllegalArgumentException(
                    "Invalid ledger posting details");
        }

        // Prevent sequential duplicate postings
        if (ledgerEntryRepository.existsByTransactionId(transactionId)) {
            throw new LedgerPostingException(
                    "Ledger entries already exist for transaction: "
                            + transactionId);
        }

        // Debit entry
        LedgerEntryEntity debit = new LedgerEntryEntity();

        debit.setTransactionId(transactionId);
        debit.setAccountId(sourceAccountId);
        debit.setEntryType(LedgerEntryType.DEBIT);
        debit.setAmount(amount);
        debit.setCurrency(currency);

        // Credit entry
        LedgerEntryEntity credit = new LedgerEntryEntity();

        credit.setTransactionId(transactionId);
        credit.setAccountId(destinationAccountId);
        credit.setEntryType(LedgerEntryType.CREDIT);
        credit.setAmount(amount);
        credit.setCurrency(currency);

        return ledgerEntryRepository.saveAllAndFlush(
                List.of(debit, credit));
    }
}
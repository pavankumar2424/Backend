package com.bank.transactions.services;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bank.transactions.entity.LedgerEntryEntity;
import com.bank.transactions.enums.LedgerEntryType;
import com.bank.transactions.repository.LedgerEntryRepository;

@Service
public class LedgerRollbackTestService {

    private final LedgerEntryRepository repository;

    public LedgerRollbackTestService(
            LedgerEntryRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void simulateFailure(String transactionId) {

        LedgerEntryEntity debit = new LedgerEntryEntity();

        debit.setTransactionId(transactionId);
        debit.setAccountId("acc-1001");
        debit.setEntryType(LedgerEntryType.DEBIT);
        debit.setAmount(new BigDecimal("5000.00"));
        debit.setCurrency("INR");

        repository.saveAndFlush(debit);

        // Simulate failure after the debit entry is inserted
        throw new RuntimeException(
                "Simulated failure before credit posting");
    }
}
package com.bank.transactions.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bank.transactions.entity.LedgerEntryEntity;

@Repository
public interface LedgerEntryRepository
        extends JpaRepository<LedgerEntryEntity, String> {

    List<LedgerEntryEntity> findByTransactionId(
            String transactionId);

    List<LedgerEntryEntity> findByAccountId(
            String accountId);

    boolean existsByTransactionId(
            String transactionId);
}

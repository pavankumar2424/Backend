package com.bank.transactions.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bank.transactions.entity.TransactionEntity;

@Repository
public interface TransactionRepository
        extends JpaRepository<TransactionEntity, String> {

    List<TransactionEntity> findBySourceAccountId(
            String sourceAccountId);

    List<TransactionEntity> findByDestinationAccountId(
            String destinationAccountId);

    List<TransactionEntity>
        findBySourceAccountIdOrDestinationAccountId(
            String sourceAccountId,
            String destinationAccountId);
}
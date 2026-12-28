package com.bank.transactions.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.bank.transactions.entity.TransactionEntity;
import com.bank.transactions.repository.TransactionRepository;
import com.bank.transactions.exception.TransactionNotFoundException;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;

    public TransactionService(
            TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    // Save transaction
    public TransactionEntity saveTransaction(
            TransactionEntity transaction) {

        return transactionRepository.save(transaction);
    }

    public TransactionEntity getTransactionById(String id) {

        return transactionRepository.findById(id)
                .orElseThrow(() ->
                        new TransactionNotFoundException(
                                "Transaction not found with ID: " + id));
    }
    // Get all transactions
    public List<TransactionEntity> getAllTransactions() {

        return transactionRepository.findAll();
    }

    public List<TransactionEntity> getTransactionHistory(
            String accountId) {

        return transactionRepository
                .findBySourceAccountIdOrDestinationAccountId(
                        accountId, accountId);
    }
}
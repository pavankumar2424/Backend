package com.bank.transactions.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import com.bank.transactions.entity.TransactionEntity;
import com.bank.transactions.services.TransactionService;
import com.bank.transactions.dto.TransferRequestDTO;
import com.bank.transactions.services.IdempotencyService;
import com.bank.transactions.entity.IdempotencyEntity;
import com.bank.transactions.exception.IdempotencyConflictException;
import com.bank.transactions.services.TransferWorkflowService;
import com.bank.transactions.dto.TransferResponseDTO;

import java.util.Optional;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

	private final TransactionService transactionService;
	private final IdempotencyService idempotencyService;
	private final TransferWorkflowService transferWorkflowService;

	

	public TransactionController(TransactionService transactionService, IdempotencyService idempotencyService,
			TransferWorkflowService transferWorkflowService) {
		super();
		this.transactionService = transactionService;
		this.idempotencyService = idempotencyService;
		this.transferWorkflowService = transferWorkflowService;
	}

	@PostMapping("/transfers")
	public ResponseEntity<TransferResponseDTO> initiateTransfer(
	        @RequestHeader("Idempotency-Key") String idempotencyKey,
	        @Valid @RequestBody TransferRequestDTO request,
	        @AuthenticationPrincipal Jwt jwt) {

	    String customerId = jwt.getSubject();

	    TransferResponseDTO response =
	            transferWorkflowService.initiateTransfer(
	                    request,
	                    idempotencyKey,
	                    customerId);

	    return ResponseEntity.status(HttpStatus.ACCEPTED)
	            .body(response);
	}

	// Save Transaction
	@PostMapping
	public ResponseEntity<TransactionEntity> saveTransaction(@RequestBody TransactionEntity transaction) {

		TransactionEntity savedTransaction = transactionService.saveTransaction(transaction);

		return ResponseEntity.status(HttpStatus.CREATED).body(savedTransaction);
	}

	// Get Transaction By ID
	@GetMapping("/{id}")
	public ResponseEntity<TransactionEntity> getTransactionById(@PathVariable String id) {

		return ResponseEntity.ok(transactionService.getTransactionById(id));
	}

	// Get All Transactions
	@GetMapping
	public ResponseEntity<List<TransactionEntity>> getAllTransactions() {

		return ResponseEntity.ok(transactionService.getAllTransactions());
	}

	// Get Transaction History
	@GetMapping("/account/{accountId}")
	public ResponseEntity<List<TransactionEntity>> getTransactionHistory(@PathVariable String accountId) {

		return ResponseEntity.ok(transactionService.getTransactionHistory(accountId));
	}
}
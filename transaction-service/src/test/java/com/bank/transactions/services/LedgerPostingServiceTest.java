package com.bank.transactions.services;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bank.transactions.TransactionServiceApplication;
import com.bank.transactions.entity.LedgerEntryEntity;
import com.bank.transactions.enums.LedgerEntryType;
import com.bank.transactions.repository.LedgerEntryRepository;
import com.bank.transactions.services.LedgerPostingService;
import com.bank.transactions.exception.LedgerPostingException;
import com.bank.transactions.entity.LedgerEntryEntity;
import com.bank.transactions.enums.LedgerEntryType;
import com.bank.transactions.exception.LedgerPostingException;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.ExecutionException;

@SpringBootTest(classes = TransactionServiceApplication.class)
@Import(LedgerRollbackTestService.class)
class LedgerPostingServiceTest {

	@Autowired
	private LedgerPostingService ledgerPostingService;

	@Autowired
	private LedgerEntryRepository ledgerEntryRepository;

	@Autowired
	private LedgerRollbackTestService rollbackTestService;

	@Test
	void shouldCreateBalancedLedgerEntries() {

		String transactionId = UUID.randomUUID().toString();

		List<LedgerEntryEntity> entries = ledgerPostingService.postLedgerEntries(transactionId, "acc-1001", "acc-1002",
				new BigDecimal("5000.00"), "INR");

		assertEquals(2, entries.size());

		BigDecimal debit = entries.stream().filter(e -> e.getEntryType() == LedgerEntryType.DEBIT)
				.map(LedgerEntryEntity::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);

		BigDecimal credit = entries.stream().filter(e -> e.getEntryType() == LedgerEntryType.CREDIT)
				.map(LedgerEntryEntity::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);

		assertEquals(0, debit.compareTo(credit));

		assertEquals(2, ledgerEntryRepository.findByTransactionId(transactionId).size());
	}

	@Test
	void shouldPreventDuplicateLedgerPosting() {

		String transactionId = UUID.randomUUID().toString();

		// First posting should succeed
		ledgerPostingService.postLedgerEntries(transactionId, "acc-1001", "acc-1002", new BigDecimal("5000.00"), "INR");

		// Second posting should fail
		assertThrows(LedgerPostingException.class, () -> {

			ledgerPostingService.postLedgerEntries(transactionId, "acc-1001", "acc-1002", new BigDecimal("5000.00"),
					"INR");
		});

		// Verify only two entries exist
		List<LedgerEntryEntity> entries = ledgerEntryRepository.findByTransactionId(transactionId);

		assertEquals(2, entries.size());
	}

	@Test
	void shouldRejectInvalidAmount() {

		String transactionId = UUID.randomUUID().toString();

		assertThrows(IllegalArgumentException.class, () -> {

			ledgerPostingService.postLedgerEntries(transactionId, "acc-1001", "acc-1002", new BigDecimal("-500.00"),
					"INR");
		});

		assertTrue(ledgerEntryRepository.findByTransactionId(transactionId).isEmpty());
	}

	@Test
	void shouldRollbackWhenCreditEntryFails() {

		String transactionId = UUID.randomUUID().toString();

		// Create an existing CREDIT entry to trigger a unique constraint
		LedgerEntryEntity existingCredit = new LedgerEntryEntity();

		existingCredit.setTransactionId(transactionId);
		existingCredit.setAccountId("acc-1002");
		existingCredit.setEntryType(LedgerEntryType.CREDIT);
		existingCredit.setAmount(new BigDecimal("5000.00"));
		existingCredit.setCurrency("INR");

		ledgerEntryRepository.saveAndFlush(existingCredit);

		// Existing duplicate check should reject posting
		assertThrows(LedgerPostingException.class, () -> {

			ledgerPostingService.postLedgerEntries(transactionId, "acc-1001", "acc-1002", new BigDecimal("5000.00"),
					"INR");
		});

		List<LedgerEntryEntity> entries = ledgerEntryRepository.findByTransactionId(transactionId);

		// Only the original CREDIT entry should exist
		assertEquals(1, entries.size());
		assertEquals(LedgerEntryType.CREDIT, entries.get(0).getEntryType());
	}

	@Test
	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	void shouldRollbackDebitWhenFailureOccurs() {

		String transactionId = UUID.randomUUID().toString();

		assertThrows(RuntimeException.class, () -> {
			rollbackTestService.simulateFailure(transactionId);
		});

		List<LedgerEntryEntity> entries = ledgerEntryRepository.findByTransactionId(transactionId);

		assertTrue(entries.isEmpty(), "Debit entry should be rolled back");
	}

	@Test
	void shouldPreventConcurrentDuplicateLedgerPosting() throws Exception {

		String transactionId = UUID.randomUUID().toString();

		ExecutorService executor = Executors.newFixedThreadPool(2);

		CountDownLatch startLatch = new CountDownLatch(1);

		try {

			Future<Boolean> first = executor.submit(() -> {
				startLatch.await();

				try {
					ledgerPostingService.postLedgerEntries(transactionId, "acc-1001", "acc-1002",
							new BigDecimal("5000.00"), "INR");

					return true;

				} catch (Exception ex) {
					return false;
				}
			});

			Future<Boolean> second = executor.submit(() -> {
				startLatch.await();

				try {
					ledgerPostingService.postLedgerEntries(transactionId, "acc-1001", "acc-1002",
							new BigDecimal("5000.00"), "INR");

					return true;

				} catch (Exception ex) {
					return false;
				}
			});

			// Start both requests
			startLatch.countDown();

			boolean firstResult = first.get(10, TimeUnit.SECONDS);
			boolean secondResult = second.get(10, TimeUnit.SECONDS);

			// Exactly one request should succeed
			assertEquals(1, (firstResult ? 1 : 0) + (secondResult ? 1 : 0));

			// Exactly two ledger entries should exist
			List<LedgerEntryEntity> entries = ledgerEntryRepository.findByTransactionId(transactionId);

			assertEquals(2, entries.size());

			assertEquals(1, entries.stream().filter(e -> e.getEntryType() == LedgerEntryType.DEBIT).count());

			assertEquals(1, entries.stream().filter(e -> e.getEntryType() == LedgerEntryType.CREDIT).count());

		} finally {
			executor.shutdownNow();
		}
	}
}
package com.nova.banking.account.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;

public final class AccountDtos {
	private AccountDtos() {
	}

	public record NomineeRequest(@NotBlank String fullName, @NotBlank String relationship,
			@NotNull @Past LocalDate dateOfBirth, @NotBlank String contactNumber,
			@NotNull @Min(1) @Max(100) Integer sharePercentage) {
	}

	public record OpenAccountRequest(@NotBlank @Pattern(regexp = "SAVINGS|CURRENT") String accountType,
			@NotBlank String branchCode, @NotBlank @Pattern(regexp = "INR") String currency,
			List<@NotNull @Valid NomineeRequest> nominees) {
	}

	public record NomineeResponse(Long id, String fullName, String relationship, LocalDate dateOfBirth,
			String contactNumber, Integer sharePercentage) {
	}

	public record AccountResponse(Long id, Long customerId, String accountNumber, String accountType, String branchCode,
			String currency, String status, Instant openedAt, List<NomineeResponse> nominees) {
	}

	public record StatusRequest(@NotBlank @Pattern(regexp = "FROZEN") String status, @NotBlank String reason) {
	}

	public record StatusHistoryResponse(String oldStatus, String newStatus, Long actorUserId, Instant changedAt,
			String reason) {
	}

	public record AccountSummary(Long customerId, long accountCount, boolean available, String reason) {
	}
}

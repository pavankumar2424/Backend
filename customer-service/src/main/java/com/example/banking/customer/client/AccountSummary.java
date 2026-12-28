package com.example.banking.customer.client;

public record AccountSummary(Long customerId, long accountCount, boolean available, String reason) {
	public static AccountSummary unavailable(Long id) {
		return new AccountSummary(id, 0, false, "Account service unavailable; count is not authoritative");
	}
}

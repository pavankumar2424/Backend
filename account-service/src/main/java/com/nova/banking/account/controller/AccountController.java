package com.nova.banking.account.controller;

import com.nova.banking.account.dto.AccountDtos.*;
import com.nova.banking.account.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.data.domain.Page;
import java.util.*;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {
	private final AccountService service;

	public AccountController(AccountService s) {
		service = s;
	}

	private Long uid(Authentication a) {
		return Long.valueOf(a.getName());
	}

	@PostMapping
	public ResponseEntity<AccountResponse> openAccount(@Valid @RequestBody OpenAccountRequest r, Authentication a,
			@RequestHeader("Authorization") String bearer) {
		return ResponseEntity.status(201).body(service.open(uid(a), bearer, r));
	}

	@GetMapping("/me")
	public Page<AccountResponse> mine(Authentication a, @RequestHeader("Authorization") String bearer,
			@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
		return service.mine(uid(a), bearer, page, size);
	}

	@GetMapping("/{id}")
	public AccountResponse getById(@PathVariable Long id, Authentication a, @RequestHeader("Authorization") String bearer) {
		return service.get(uid(a), bearer, id);
	}

	@PatchMapping("/{id}/freeze")
	public AccountResponse freezeAccount(@PathVariable Long id, @Valid @RequestBody StatusRequest r, Authentication a,
			@RequestHeader("Authorization") String bearer) {
		return service.freeze(uid(a), bearer, id, r);
	}

	@GetMapping("/{id}/history")
	public List<StatusHistoryResponse> history(@PathVariable Long id, Authentication a,
			@RequestHeader("Authorization") String bearer) {
		return service.history(uid(a), bearer, id);
	}

	@GetMapping("/internal/customers/{customerId}/summary")
	public AccountSummary summary(@PathVariable Long customerId, Authentication a,
			@RequestHeader("Authorization") String bearer) {
		return service.summary(uid(a), bearer, customerId);
	}
}

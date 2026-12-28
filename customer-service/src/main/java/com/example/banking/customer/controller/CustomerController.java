package com.example.banking.customer.controller;

import com.example.banking.customer.dto.*;
import com.example.banking.customer.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.access.prepost.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.*;
import org.springframework.data.web.PageableDefault;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {
	private final CustomerService service;

	public CustomerController(CustomerService service) {
		this.service = service;
	}

	private Long uid(Authentication auth) {
		return Long.valueOf(auth.getName());
	}

	private boolean staff(Authentication auth) {
		return auth.getAuthorities().stream()
				.anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_BANK_STAFF"));
	}

	private void requireStaff(Authentication a) {
		if (!staff(a))
			throw new com.example.banking.customer.exception.ApiException(HttpStatus.FORBIDDEN, "Staff only");
	}

	@PostMapping
	public ResponseEntity<CustomerResponse> create(@Valid @RequestBody CreateCustomerRequest r, Authentication a) {
		return ResponseEntity.status(201).body(service.create(uid(a), r));
	}

	@GetMapping("/me")
	public CustomerResponse me(Authentication a) {
		return service.me(uid(a));
	}

	@GetMapping("/{id}")
	public CustomerResponse get(@PathVariable Long id, Authentication a) {
		return service.get(id, uid(a), staff(a));
	}

	@PutMapping("/me")
	public CustomerResponse update(@Valid @RequestBody UpdateCustomerRequest r, Authentication a) {
		return service.update(uid(a), r);
	}

	@PostMapping("/me/addresses")
	public ResponseEntity<AddressResponse> addAddress(@Valid @RequestBody AddressRequest r, Authentication a) {
		return ResponseEntity.status(201).body(service.addAddress(uid(a), r));
	}

	@DeleteMapping("/me/addresses/{id}")
	public ResponseEntity<Void> removeAddress(@PathVariable Long id, Authentication a) {
		service.deleteAddress(uid(a), id);
		return ResponseEntity.noContent().build();
	}

	@PostMapping("/me/nominees")
	public ResponseEntity<NomineeResponse> addNominee(@Valid @RequestBody NomineeRequest r, Authentication a) {
		return ResponseEntity.status(201).body(service.addNominee(uid(a), r));
	}

	@DeleteMapping("/me/nominees/{id}")
	public ResponseEntity<Void> removeNominee(@PathVariable Long id, Authentication a) {
		service.deleteNominee(uid(a), id);
		return ResponseEntity.noContent().build();
	}

	@GetMapping
	public Page<CustomerResponse> list(@PageableDefault(size = 20) Pageable pageable, Authentication a) {
		requireStaff(a);
		return service.list(pageable);
	}

	@PatchMapping("/{id}/status")
	public CustomerResponse status(@PathVariable Long id, @Valid @RequestBody StatusRequest r, Authentication a) {
		requireStaff(a);
		return service.changeStatus(id, r);
	}
}

package bank.kyc.controller;

import bank.kyc.dto.KycDtos.*;
import bank.kyc.service.KycService;
import bank.kyc.support.Support;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import bank.kyc.dto.KycDtos.EligibilityResponse;

@RestController
@RequestMapping("/api/kyc")
public class KycController {
	private final KycService service;

	public KycController(KycService service) {
		this.service = service;
	}

	@PostMapping("/applications")
	@ResponseStatus(HttpStatus.CREATED)
	@PreAuthorize("hasRole('CUSTOMER')")
	public ApplicationResponse create(@Valid @RequestBody ApplicationRequest request) {
		return service.create(Support.uid(), request);
	}

	@PutMapping("/applications/{id}")
	@PreAuthorize("hasRole('CUSTOMER')")
	public ApplicationResponse update(@PathVariable String id, @Valid @RequestBody ApplicationRequest request) {
		return service.updateDraft(Support.uid(), id, request);
	}

	@GetMapping("/applications/{id}")
	@PreAuthorize("hasAnyRole('CUSTOMER','KYC_REVIEWER')")
	public ApplicationResponse get(@PathVariable String id) {
		return service.get(Support.uid(), Support.role("KYC_REVIEWER"), id);
	}

	@GetMapping("/review/queue")
	@PreAuthorize("hasRole('KYC_REVIEWER')")
	public Page<QueueItem> queue(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size) {
		return service.queue(page, size);
	}

	@GetMapping("/review/assigned")
	@PreAuthorize("hasRole('KYC_REVIEWER')")
	public Page<QueueItem> assigned(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size) {
		return service.assigned(Support.uid(), page, size);
	}

	@PostMapping("/applications/{id}/claim")
	@PreAuthorize("hasRole('KYC_REVIEWER')")
	public ApplicationResponse claim(@PathVariable String id) {
		return service.claim(Support.uid(), id);
	}

	@PatchMapping("/applications/{id}/decision")
	@PreAuthorize("hasRole('KYC_REVIEWER')")
	public ApplicationResponse decide(@PathVariable String id, @Valid @RequestBody DecisionRequest request) {
		System.out.println("JWT Reviewer: [" + Support.uid() + "]");
		return service.decide(Support.uid(), id, request);
	}

	@GetMapping("/applications/me")
	@PreAuthorize("hasRole('CUSTOMER')")
	public List<ApplicationResponse> mine() {
		return service.mine(Support.uid());
	}

	// ADD NEW METHOD HERE

	@GetMapping("/eligibility/me")
	@PreAuthorize("hasRole('CUSTOMER')")
	public EligibilityResponse myEligibility() {

		String customerId = Support.uid();

		return service.eligibility(customerId);
	}

}
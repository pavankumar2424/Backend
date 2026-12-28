package bank.kyc.controller;

import bank.kyc.dto.KycDtos.EligibilityResponse;
import bank.kyc.service.KycService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/kyc")
public class KycInternalController {
    private final KycService service;

    public KycInternalController(KycService service) {
        this.service = service;
    }

    @GetMapping("/customers/{customerId}/eligibility")
    @PreAuthorize("hasRole('INTERNAL')")
    public EligibilityResponse eligibility(@PathVariable String customerId) {
        return service.eligibility(customerId);
    }
}

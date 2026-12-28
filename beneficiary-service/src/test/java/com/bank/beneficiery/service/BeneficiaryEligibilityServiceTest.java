package com.bank.beneficiery.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.bank.beneficiery.exception.BeneficiaryNotFoundException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

import com.bank.beneficiery.entity.BeneficiaryEntity;
import com.bank.beneficiery.enums.BeneficiaryStatus;
import com.bank.beneficiery.repository.BeneficiaryRepository;

@ExtendWith(MockitoExtension.class)
class BeneficiaryEligibilityServiceTest {

    @Mock
    private BeneficiaryRepository beneficiaryRepository;

    @InjectMocks
    private BeneficiaryEligibilityService eligibilityService;

    private BeneficiaryEntity beneficiary;

    @BeforeEach
    void setup() {
        beneficiary = new BeneficiaryEntity();
        beneficiary.setBeneficiaryId("ben-1001");
        beneficiary.setCustomerId("customer-101");
    }

    @Test
    void pendingBeneficiaryShouldNotBeEligible() {

        beneficiary.setStatus(BeneficiaryStatus.PENDING);

        when(beneficiaryRepository.findByBeneficiaryIdAndCustomerId(
                "ben-1001", "customer-101"))
                .thenReturn(Optional.of(beneficiary));

        assertFalse(eligibilityService.isEligibleForTransfer(
                "ben-1001", "customer-101"));
    }

    @Test
    void verifiedBeneficiaryAfterCoolingPeriodShouldBeEligible() {

        beneficiary.setStatus(BeneficiaryStatus.VERIFIED);
        beneficiary.setCoolingPeriodEnd(
                Instant.now().minus(1, ChronoUnit.HOURS));

        when(beneficiaryRepository.findByBeneficiaryIdAndCustomerId(
                "ben-1001", "customer-101"))
                .thenReturn(Optional.of(beneficiary));

        assertTrue(eligibilityService.isEligibleForTransfer(
                "ben-1001", "customer-101"));
    }

    @Test
    void verifiedBeneficiaryDuringCoolingPeriodShouldNotBeEligible() {

        beneficiary.setStatus(BeneficiaryStatus.VERIFIED);
        beneficiary.setCoolingPeriodEnd(
                Instant.now().plus(1, ChronoUnit.HOURS));

        when(beneficiaryRepository.findByBeneficiaryIdAndCustomerId(
                "ben-1001", "customer-101"))
                .thenReturn(Optional.of(beneficiary));

        assertFalse(eligibilityService.isEligibleForTransfer(
                "ben-1001", "customer-101"));
    }
    @Test
    void rejectedBeneficiaryShouldNotBeEligible() {

        beneficiary.setStatus(BeneficiaryStatus.REJECTED);

        beneficiary.setCoolingPeriodEnd(
                Instant.now().minus(1, ChronoUnit.HOURS));

        when(beneficiaryRepository.findByBeneficiaryIdAndCustomerId(
                "ben-1001", "customer-101"))
                .thenReturn(Optional.of(beneficiary));

        boolean result = eligibilityService.isEligibleForTransfer(
                "ben-1001", "customer-101");

        assertFalse(result);
    }
    @Test
    void deactivatedBeneficiaryShouldNotBeEligible() {

        beneficiary.setStatus(BeneficiaryStatus.DEACTIVATED);

        beneficiary.setCoolingPeriodEnd(
                Instant.now().minus(1, ChronoUnit.HOURS));

        when(beneficiaryRepository.findByBeneficiaryIdAndCustomerId(
                "ben-1001", "customer-101"))
                .thenReturn(Optional.of(beneficiary));

        boolean result = eligibilityService.isEligibleForTransfer(
                "ben-1001", "customer-101");

        assertFalse(result);
    }
}
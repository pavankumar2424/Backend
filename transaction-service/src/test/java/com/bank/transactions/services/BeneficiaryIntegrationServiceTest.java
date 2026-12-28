package com.bank.transactions.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.bank.transactions.client.BeneficiaryServiceClient;
import com.bank.transactions.dto.BeneficiaryEligibilityResponseDTO;

import com.bank.transactions.exception.BeneficiaryNotFoundException;
import com.bank.transactions.exception.BeneficiaryServiceUnavailableException;
import com.bank.transactions.exception.DownstreamAuthenticationException;
import com.bank.transactions.exception.DownstreamAccessDeniedException;
import java.net.SocketTimeoutException;

import feign.RetryableException;
import com.bank.transactions.exception.BeneficiaryServiceTimeoutException;

import feign.FeignException;
import feign.Request;

import java.nio.charset.StandardCharsets;
import java.util.Map;

@ExtendWith(MockitoExtension.class)
class BeneficiaryIntegrationServiceTest {

    @Mock
    private BeneficiaryServiceClient beneficiaryClient;

    @InjectMocks
    private BeneficiaryIntegrationService integrationService;

    private Request feignRequest;

    @BeforeEach
    void setup() {

        feignRequest = Request.create(
                Request.HttpMethod.GET,
                "/api/beneficiaries/ben-1001/eligibility",
                Map.of(),
                null,
                StandardCharsets.UTF_8,
                null
        );
    }

    @Test
    void shouldReturnEligibilityWhenServiceRespondsSuccessfully() {

        BeneficiaryEligibilityResponseDTO response =
                new BeneficiaryEligibilityResponseDTO();

        response.setBeneficiaryId("ben-1001");
        response.setEligibleForTransfer(false);

        when(beneficiaryClient.checkEligibility("ben-1001"))
                .thenReturn(response);

        BeneficiaryEligibilityResponseDTO result =
                integrationService.checkEligibility("ben-1001");

        assertNotNull(result);
        assertFalse(result.isEligibleForTransfer());
    }

    @Test
    void shouldHandleBeneficiaryNotFound() {

        when(beneficiaryClient.checkEligibility("ben-1001"))
                .thenThrow(new FeignException.NotFound(
                        "Not Found",
                        feignRequest,
                        null,
                        Map.of()
                ));

        assertThrows(BeneficiaryNotFoundException.class, () ->
                integrationService.checkEligibility("ben-1001"));
    }

    @Test
    void shouldHandleDownstreamUnauthorized() {

        when(beneficiaryClient.checkEligibility("ben-1001"))
                .thenThrow(new FeignException.Unauthorized(
                        "Unauthorized",
                        feignRequest,
                        null,
                        Map.of()
                ));

        assertThrows(DownstreamAuthenticationException.class, () ->
                integrationService.checkEligibility("ben-1001"));
    }

    @Test
    void shouldHandleDownstreamForbidden() {

        when(beneficiaryClient.checkEligibility("ben-1001"))
                .thenThrow(new FeignException.Forbidden(
                        "Forbidden",
                        feignRequest,
                        null,
                        Map.of()
                ));

        assertThrows(DownstreamAccessDeniedException.class, () ->
                integrationService.checkEligibility("ben-1001"));
    }

    @Test
    void shouldHandleServiceUnavailable() {

        when(beneficiaryClient.checkEligibility("ben-1001"))
                .thenThrow(new FeignException.ServiceUnavailable(
                        "Service Unavailable",
                        feignRequest,
                        null,
                        Map.of()
                ));

        assertThrows(BeneficiaryServiceUnavailableException.class, () ->
                integrationService.checkEligibility("ben-1001"));
    }
    @Test
    void shouldHandleBeneficiaryTimeout() {

        RetryableException timeoutException =
                new RetryableException(
                        504,
                        "Read timed out",
                        Request.HttpMethod.GET,
                        new SocketTimeoutException("Read timed out"),
                        (Long) null,
                        feignRequest
                );

        when(beneficiaryClient.checkEligibility("ben-1001"))
                .thenThrow(timeoutException);

        assertThrows(
                BeneficiaryServiceTimeoutException.class,
                () -> integrationService.checkEligibility("ben-1001")
        );
    }
}
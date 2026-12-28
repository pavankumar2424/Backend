package com.bank.transactions.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.bank.transactions.client.KycServiceClient;
import com.bank.transactions.dto.KycEligibilityResponseDTO;
import com.bank.transactions.exception.KycServiceTimeoutException;
import com.bank.transactions.exception.KycServiceUnavailableException;
import com.bank.transactions.exception.KycDownstreamException;
import com.bank.transactions.exception.KycDownstreamException;
import feign.FeignException;

import feign.FeignException;
import feign.Request;
import feign.RetryableException;

@ExtendWith(MockitoExtension.class)
class KycIntegrationServiceTest {

    @Mock
    private KycServiceClient kycServiceClient;

    @InjectMocks
    private KycIntegrationService kycIntegrationService;

    private static final String CUSTOMER_ID =
            "kyc-customer5@example.com";

    private Request createFeignRequest() {

        return Request.create(
                Request.HttpMethod.GET,
                "/api/kyc/eligibility/me",
                Map.of(),
                null,
                StandardCharsets.UTF_8,
                null
        );
    }

    // Test 1: Approved KYC
    @Test
    void shouldReturnTrueWhenKycApproved() {

        KycEligibilityResponseDTO response =
                new KycEligibilityResponseDTO();

        response.setCustomerId(CUSTOMER_ID);
        response.setApproved(true);

        when(kycServiceClient.checkEligibility())
                .thenReturn(response);

        assertTrue(
                kycIntegrationService.isKycApproved(CUSTOMER_ID)
        );
    }

    // Test 2: Unapproved KYC
    @Test
    void shouldReturnFalseWhenKycNotApproved() {

        KycEligibilityResponseDTO response =
                new KycEligibilityResponseDTO();

        response.setCustomerId(CUSTOMER_ID);
        response.setApproved(false);

        when(kycServiceClient.checkEligibility())
                .thenReturn(response);

        assertFalse(
                kycIntegrationService.isKycApproved(CUSTOMER_ID)
        );
    }

    // Test 3: Customer identity mismatch
    @Test
    void shouldReturnFalseForDifferentCustomer() {

        KycEligibilityResponseDTO response =
                new KycEligibilityResponseDTO();

        response.setCustomerId("another-customer@example.com");
        response.setApproved(true);

        when(kycServiceClient.checkEligibility())
                .thenReturn(response);

        assertFalse(
                kycIntegrationService.isKycApproved(CUSTOMER_ID)
        );
    }

    // Test 4: KYC Service unavailable
    @Test
    void shouldHandleKycServiceUnavailable() {

        Request request = createFeignRequest();

        FeignException.ServiceUnavailable exception =
                new FeignException.ServiceUnavailable(
                        "Service Unavailable",
                        request,
                        null,
                        Map.of()
                );

        when(kycServiceClient.checkEligibility())
                .thenThrow(exception);

        assertThrows(
                KycServiceUnavailableException.class,
                () -> kycIntegrationService.isKycApproved(CUSTOMER_ID)
        );
    }

    // Test 5: KYC Service timeout
    @Test
    void shouldHandleKycServiceTimeout() {

        Request request = createFeignRequest();

        RetryableException timeoutException =
                new RetryableException(
                        504,
                        "Read timed out",
                        Request.HttpMethod.GET,
                        new SocketTimeoutException("Read timed out"),
                        (Long) null,
                        request
                );

        when(kycServiceClient.checkEligibility())
                .thenThrow(timeoutException);

        assertThrows(
                KycServiceTimeoutException.class,
                () -> kycIntegrationService.isKycApproved(CUSTOMER_ID)
        );
    }
    @Test
    void shouldHandleDownstreamUnauthorized() {

        Request request = createFeignRequest();

        when(kycServiceClient.checkEligibility())
                .thenThrow(new FeignException.Unauthorized(
                        "Unauthorized",
                        request,
                        null,
                        Map.of()
                ));

        KycDownstreamException exception = assertThrows(
                KycDownstreamException.class,
                () -> kycIntegrationService.isKycApproved(CUSTOMER_ID)
        );

        assertEquals(502, exception.getStatus());
    }
    @Test
    void shouldHandleDownstreamForbidden() {

        Request request = createFeignRequest();

        when(kycServiceClient.checkEligibility())
                .thenThrow(new FeignException.Forbidden(
                        "Forbidden",
                        request,
                        null,
                        Map.of()
                ));

        KycDownstreamException exception = assertThrows(
                KycDownstreamException.class,
                () -> kycIntegrationService.isKycApproved(CUSTOMER_ID)
        );

        assertEquals(502, exception.getStatus());
    }
    @Test
    void shouldHandleDownstreamNotFound() {

        Request request = createFeignRequest();

        when(kycServiceClient.checkEligibility())
                .thenThrow(new FeignException.NotFound(
                        "Not Found",
                        request,
                        null,
                        Map.of()
                ));

        KycDownstreamException exception = assertThrows(
                KycDownstreamException.class,
                () -> kycIntegrationService.isKycApproved(CUSTOMER_ID)
        );

        assertEquals(502, exception.getStatus());
    }
    @Test
    void shouldHandleUnexpectedFeignError() {

        Request request = createFeignRequest();

        when(kycServiceClient.checkEligibility())
                .thenThrow(new FeignException.InternalServerError(
                        "Internal Server Error",
                        request,
                        null,
                        Map.of()
                ));

        KycDownstreamException exception = assertThrows(
                KycDownstreamException.class,
                () -> kycIntegrationService.isKycApproved(CUSTOMER_ID)
        );

        assertEquals(502, exception.getStatus());
    }
}
package com.bank.transactions.services;

import java.net.SocketTimeoutException;

import org.springframework.stereotype.Service;

import com.bank.transactions.client.BeneficiaryServiceClient;
import com.bank.transactions.dto.BeneficiaryEligibilityResponseDTO;

import com.bank.transactions.exception.BeneficiaryNotFoundException;
import com.bank.transactions.exception.BeneficiaryServiceUnavailableException;
import com.bank.transactions.exception.BeneficiaryServiceTimeoutException;
import com.bank.transactions.exception.DownstreamAuthenticationException;
import com.bank.transactions.exception.DownstreamAccessDeniedException;

import feign.FeignException;
import feign.RetryableException;

@Service
public class BeneficiaryIntegrationService {

    private final BeneficiaryServiceClient beneficiaryClient;

    public BeneficiaryIntegrationService(
            BeneficiaryServiceClient beneficiaryClient) {

        this.beneficiaryClient = beneficiaryClient;
    }

    public BeneficiaryEligibilityResponseDTO checkEligibility(
            String beneficiaryId) {

        try {

            return beneficiaryClient.checkEligibility(beneficiaryId);

        } catch (FeignException.NotFound ex) {

            throw new BeneficiaryNotFoundException(
                    "Beneficiary not found");

        } catch (FeignException.Unauthorized ex) {

            throw new DownstreamAuthenticationException(
                    "Beneficiary Service rejected authentication");

        } catch (FeignException.Forbidden ex) {

            throw new DownstreamAccessDeniedException(
                    "Access denied by Beneficiary Service");

        } catch (RetryableException ex) {

            if (isTimeout(ex)) {

                throw new BeneficiaryServiceTimeoutException(
                        "Beneficiary verification timed out");
            }

            throw new BeneficiaryServiceUnavailableException(
                    "Beneficiary Service is temporarily unavailable");

        } catch (FeignException.ServiceUnavailable ex) {

            throw new BeneficiaryServiceUnavailableException(
                    "Beneficiary Service is temporarily unavailable");
        }
    }

    private boolean isTimeout(Throwable exception) {

        Throwable cause = exception;

        while (cause != null) {

            if (cause instanceof SocketTimeoutException) {
                return true;
            }

            cause = cause.getCause();
        }

        return false;
    }
}
package com.bank.transactions.services;

import java.net.SocketTimeoutException;

import org.springframework.stereotype.Service;

import com.bank.transactions.client.KycServiceClient;
import com.bank.transactions.dto.KycEligibilityResponseDTO;

import com.bank.transactions.exception.KycServiceTimeoutException;
import com.bank.transactions.exception.KycServiceUnavailableException;
import com.bank.transactions.exception.KycDownstreamException;

import feign.FeignException;
import feign.RetryableException;

@Service
public class KycIntegrationService {

    private final KycServiceClient kycServiceClient;

    public KycIntegrationService(
            KycServiceClient kycServiceClient) {

        this.kycServiceClient = kycServiceClient;
    }

    public boolean isKycApproved(String customerId) {

        try {

            KycEligibilityResponseDTO response =
                    kycServiceClient.checkEligibility();

            return response != null
                    && customerId != null
                    && customerId.equals(response.getCustomerId())
                    && response.isApproved();

        } catch (RetryableException ex) {

            if (isTimeout(ex)) {

                throw new KycServiceTimeoutException(
                        "KYC verification timed out");
            }

            throw new KycServiceUnavailableException(
                    "KYC Service is temporarily unavailable");

        } catch (FeignException.ServiceUnavailable ex) {

            throw new KycServiceUnavailableException(
                    "KYC Service is temporarily unavailable");

        } catch (FeignException.Unauthorized ex) {

            throw new KycDownstreamException(
                    502,
                    "KYC Service rejected authentication");

        } catch (FeignException.Forbidden ex) {

            throw new KycDownstreamException(
                    502,
                    "KYC Service denied access");

        } catch (FeignException.NotFound ex) {

            throw new KycDownstreamException(
                    502,
                    "KYC eligibility endpoint not found");

        } catch (FeignException ex) {

            throw new KycDownstreamException(
                    502,
                    "Unexpected KYC Service error");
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
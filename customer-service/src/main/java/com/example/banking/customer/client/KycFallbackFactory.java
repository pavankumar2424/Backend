package com.example.banking.customer.client;

import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.example.banking.customer.exception.ApiException;
import org.springframework.http.HttpStatus;

@Component
public class KycFallbackFactory implements FallbackFactory<KycClient> {

    private static final Logger log =
            LoggerFactory.getLogger(KycFallbackFactory.class);

    @Override
    public KycClient create(Throwable cause) {

        log.warn(
                "KYC eligibility lookup failed: {}",
                cause.getClass().getSimpleName()
        );

        return bearer -> {
            throw new ApiException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "KYC Service unavailable"
            );
        };
    }
}
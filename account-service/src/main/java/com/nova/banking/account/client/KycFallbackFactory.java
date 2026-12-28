package com.nova.banking.account.client;

import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class KycFallbackFactory implements FallbackFactory<KycClient> {

    private static final Logger log =
            LoggerFactory.getLogger(KycFallbackFactory.class);

    @Override
    public KycClient create(Throwable cause) {

        log.warn("KYC eligibility lookup failed: {}",
                cause.getClass().getSimpleName());

        return (customerId, internalSecret) -> {
            throw new IllegalStateException(
                    "KYC eligibility unavailable", cause);
        };
    }
}
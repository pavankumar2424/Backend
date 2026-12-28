package com.bank.transactions.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;

import feign.RequestInterceptor;

public class KycFeignConfig {

    @Bean
    public RequestInterceptor kycRequestInterceptor(
            @Value("${app.kyc.internal-secret}") String internalSecret) {

        if (internalSecret == null || internalSecret.isBlank()) {
            throw new IllegalStateException(
                    "KYC internal secret is not configured");
        }

        return requestTemplate -> {

            requestTemplate.removeHeader("Authorization");

            requestTemplate.header(
                    "X-Internal-Secret",
                    internalSecret
            );
        };
    }
}

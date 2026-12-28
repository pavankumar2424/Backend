package com.bank.transactions.config;

import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

public class FeignClientConfig {

    @Bean
    public RequestInterceptor jwtRequestInterceptor() {

        return requestTemplate -> {

            Authentication authentication =
                    SecurityContextHolder.getContext()
                            .getAuthentication();

            if (authentication instanceof JwtAuthenticationToken jwtAuth
                    && authentication.isAuthenticated()) {

                String token = jwtAuth.getToken().getTokenValue();

                requestTemplate.header(
                        "Authorization",
                        "Bearer " + token);
            }
        };
    }
}
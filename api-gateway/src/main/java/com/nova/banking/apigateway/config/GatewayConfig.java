package com.nova.banking.apigateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

@Configuration
public class GatewayConfig {

    @Bean
    public CorsWebFilter corsWebFilter() {
        CorsConfiguration cors = new CorsConfiguration();
        cors.setAllowedOrigins(java.util.List.of("http://localhost:5173"));
        cors.setAllowedMethods(java.util.List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        cors.setAllowedHeaders(java.util.List.of("*"));
        cors.setExposedHeaders(java.util.List.of("Authorization", "Idempotency-Key"));
        cors.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", cors);
        return new CorsWebFilter(source);
    }

    @Bean
    public RouteLocator routes(RouteLocatorBuilder builder) {

        return builder.routes()

            // Auth Service
            .route("auth-service", r -> r
                .path("/api/auth/**")
                .uri("lb://auth-service"))

            // KYC Service
            .route("kyc-service", r -> r
                .path("/api/kyc/**")
                .uri("lb://kyc-service"))

            // Beneficiary Service
            .route("beneficiary-service", r -> r
                .path("/api/beneficiaries/**")
                .uri("lb://beneficiary-service"))

            // Transaction Service
            .route("transaction-service", r -> r
                .path("/api/transactions/**")
                .uri("lb://transaction-service"))

            // Notification Service
            .route("notification-service", r -> r
                .path("/api/notifications/**")
                .uri("lb://notification-service"))
            
            .route("customer-service", r -> r
                    .path("/api/customers/**") //Uses Ant-style path patterns (/**) to match the base path and all nested sub-paths.

                    .uri("lb://customer-service")) //lb:// tells Gateway to resolve the service name through Eureka and use client-side load balancing.
            .route("account-service", r -> r
                    .path("/api/accounts/**") //Uses Ant-style path patterns (/**) to match the base path and all nested sub-paths.

                    .uri("lb://account-service"))

            .build();
    }
}

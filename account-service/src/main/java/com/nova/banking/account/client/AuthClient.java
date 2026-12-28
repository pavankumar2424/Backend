package com.nova.banking.account.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(
    name = "auth-service",
    contextId = "accountAuthClient"
)
public interface AuthClient {

    @GetMapping("/api/auth/me")
    AuthIdentity me(
        @RequestHeader("Authorization") String bearer
    );

    record AuthIdentity(
        Long userId,
        String email,
        String role
    ) {}
}
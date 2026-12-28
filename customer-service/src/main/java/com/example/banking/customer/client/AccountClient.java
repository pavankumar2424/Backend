package com.example.banking.customer.client;
import org.springframework.cloud.openfeign.FeignClient;import org.springframework.web.bind.annotation.*;
@FeignClient(name="account-service",contextId="customerAccountClient",fallbackFactory=AccountFallbackFactory.class)
public interface AccountClient {
 @GetMapping("/api/accounts/internal/customers/{customerId}/summary") AccountSummary summary(@PathVariable("customerId") Long customerId,@RequestHeader("Authorization") String bearer);
}

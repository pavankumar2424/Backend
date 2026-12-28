package com.nova.banking.account.client;
import org.springframework.cloud.openfeign.FeignClient;import org.springframework.web.bind.annotation.*;
@FeignClient(name="customer-service",contextId="accountCustomerClient",fallbackFactory=CustomerFallbackFactory.class)
public interface CustomerClient {
@GetMapping("/api/customers/me") CustomerProfile me(@RequestHeader("Authorization") String bearer);
record CustomerProfile(Long id,Long userId,String customerNumber,String status,String riskLevel){}
}

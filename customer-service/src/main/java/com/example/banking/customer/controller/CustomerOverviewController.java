package com.example.banking.customer.controller;
import com.example.banking.customer.dto.CustomerOverview;import com.example.banking.customer.service.CustomerOverviewService;import org.springframework.security.core.Authentication;import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/customers/me") public class CustomerOverviewController {
 private final CustomerOverviewService service;public CustomerOverviewController(CustomerOverviewService service){this.service=service;}
 @GetMapping("/overview") public CustomerOverview overview(Authentication auth,@RequestHeader("Authorization") String bearer){return service.overview(Long.valueOf(auth.getName()),bearer);}
}

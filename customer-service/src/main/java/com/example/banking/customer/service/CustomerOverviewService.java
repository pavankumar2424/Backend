package com.example.banking.customer.service;

import com.example.banking.customer.client.*;
import com.example.banking.customer.dto.*;
import org.springframework.stereotype.Service;

@Service
public class CustomerOverviewService {

    private final CustomerService customers;
    private final KycClient kyc;
    private final AccountClient accounts;

    public CustomerOverviewService(
            CustomerService customers,
            KycClient kyc,
            AccountClient accounts) {

        this.customers = customers;
        this.kyc = kyc;
        this.accounts = accounts;
    }

    public CustomerOverview overview(
            Long userId,
            String bearer) {

        CustomerResponse c = customers.me(userId);

        // Forward the customer's JWT to KYC Service
        KycClient.EligibilityResponse k =
                kyc.eligibility(bearer);

        // Existing Account Service integration
        AccountSummary a =
                accounts.summary(c.id(), bearer);

        boolean complete =
                k != null
                && a != null
                && k.customerId() != null
                && c.email().equalsIgnoreCase(k.customerId())
                && k.approved()
                && a.available();

        return new CustomerOverview(c, k, a, complete);
    }
}
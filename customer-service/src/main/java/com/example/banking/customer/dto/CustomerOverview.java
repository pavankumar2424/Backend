package com.example.banking.customer.dto;

import com.example.banking.customer.client.KycClient;
import com.example.banking.customer.client.AccountSummary;

public record CustomerOverview(
        CustomerResponse customer,
        KycClient.EligibilityResponse kyc,
        AccountSummary accounts,
        boolean complete
) {}
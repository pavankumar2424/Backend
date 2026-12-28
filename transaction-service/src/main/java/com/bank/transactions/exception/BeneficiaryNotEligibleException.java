package com.bank.transactions.exception;

public class BeneficiaryNotEligibleException
        extends RuntimeException {

    public BeneficiaryNotEligibleException(String message) {
        super(message);
    }
}
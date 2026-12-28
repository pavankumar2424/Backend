package com.bank.transactions.exception;

public class BeneficiaryServiceTimeoutException
        extends RuntimeException {

    public BeneficiaryServiceTimeoutException(String message) {
        super(message);
    }
}
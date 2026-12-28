package com.bank.transactions.exception;

public class BeneficiaryServiceUnavailableException
        extends RuntimeException {

    public BeneficiaryServiceUnavailableException(String message) {
        super(message);
    }
}
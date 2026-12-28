package com.bank.transactions.exception;

public class KycServiceUnavailableException
        extends RuntimeException {

    public KycServiceUnavailableException(String message) {
        super(message);
    }
}
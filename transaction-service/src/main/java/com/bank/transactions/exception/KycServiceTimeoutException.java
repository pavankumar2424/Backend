package com.bank.transactions.exception;

public class KycServiceTimeoutException extends RuntimeException {

    public KycServiceTimeoutException(String message) {
        super(message);
    }
}
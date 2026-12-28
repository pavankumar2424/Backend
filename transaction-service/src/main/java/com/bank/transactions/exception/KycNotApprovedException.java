package com.bank.transactions.exception;

public class KycNotApprovedException extends RuntimeException {

    public KycNotApprovedException(String message) {
        super(message);
    }
}
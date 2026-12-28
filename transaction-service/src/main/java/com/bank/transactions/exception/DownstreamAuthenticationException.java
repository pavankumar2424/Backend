package com.bank.transactions.exception;

public class DownstreamAuthenticationException
        extends RuntimeException {

    public DownstreamAuthenticationException(String message) {
        super(message);
    }
}
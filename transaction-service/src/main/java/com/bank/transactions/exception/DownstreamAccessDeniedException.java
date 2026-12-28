package com.bank.transactions.exception;

public class DownstreamAccessDeniedException
        extends RuntimeException {

    public DownstreamAccessDeniedException(String message) {
        super(message);
    }
}
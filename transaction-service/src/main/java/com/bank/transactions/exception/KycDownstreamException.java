package com.bank.transactions.exception;

public class KycDownstreamException extends RuntimeException {

    private final int status;

    public KycDownstreamException(
            int status,
            String message) {

        super(message);
        this.status = status;
    }

    public int getStatus() {
        return status;
    }
}
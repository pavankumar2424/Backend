package com.bank.transactions.exception;

public class LedgerPostingException extends RuntimeException {

    public LedgerPostingException(String message) {
        super(message);
    }
}
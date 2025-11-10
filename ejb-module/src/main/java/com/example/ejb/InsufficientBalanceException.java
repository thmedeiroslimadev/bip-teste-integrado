package com.example.ejb;

public class InsufficientBalanceException extends com.example.ejb.domain.exceptions.InsufficientBalanceException {
    
    private static final long serialVersionUID = 1L;

    public InsufficientBalanceException(String message) {
        super(message);
    }
}


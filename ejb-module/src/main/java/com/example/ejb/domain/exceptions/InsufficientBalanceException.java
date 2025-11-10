package com.example.ejb.domain.exceptions;

import com.example.ejb.domain.valueobjects.Money;

import java.text.NumberFormat;
import java.util.Locale;

public class InsufficientBalanceException extends RuntimeException {
    
    private static final long serialVersionUID = 1L;

    public InsufficientBalanceException(String message) {
        super(message);
    }

    public InsufficientBalanceException(Money available, Money requested) {
        super(String.format("Saldo insuficiente para realizar a operação. Saldo disponível: %s, Valor solicitado: %s", 
            formatMoney(available), formatMoney(requested)));
    }
    
    private static String formatMoney(Money money) {
        NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
        return formatter.format(money.getValue());
    }
}


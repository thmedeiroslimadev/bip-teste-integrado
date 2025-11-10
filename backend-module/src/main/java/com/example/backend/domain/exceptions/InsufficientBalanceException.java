package com.example.backend.domain.exceptions;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

public class InsufficientBalanceException extends RuntimeException {
    
    public InsufficientBalanceException(Long beneficioId, BigDecimal saldoAtual, BigDecimal valorSolicitado) {
        super(String.format("Saldo insuficiente para realizar a operação. Benefício ID: %d, Saldo disponível: %s, Valor solicitado: %s", 
            beneficioId, formatMoney(saldoAtual), formatMoney(valorSolicitado)));
    }
    
    public InsufficientBalanceException(String message) {
        super(message);
    }
    
    public InsufficientBalanceException(String message, Throwable cause) {
        super(message, cause);
    }
    
    private static String formatMoney(BigDecimal value) {
        NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
        return formatter.format(value);
    }
}


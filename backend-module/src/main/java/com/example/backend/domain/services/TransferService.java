package com.example.backend.domain.services;

import com.example.backend.domain.entities.BeneficioDomain;
import com.example.backend.domain.exceptions.InvalidTransferException;
import com.example.backend.domain.valueobjects.Money;

import java.util.Objects;

public class TransferService {

    public void transfer(BeneficioDomain from, BeneficioDomain to, Money amount) {
        Objects.requireNonNull(from, "O benefício de origem é obrigatório");
        Objects.requireNonNull(to, "O benefício de destino é obrigatório");
        Objects.requireNonNull(amount, "O valor da transferência é obrigatório");

        if (!from.hasId()) {
            throw new InvalidTransferException("O benefício de origem não está cadastrado no sistema");
        }

        if (!to.hasId()) {
            throw new InvalidTransferException("O benefício de destino não está cadastrado no sistema");
        }

        if (from.getId().equals(to.getId())) {
            throw new InvalidTransferException("Não é possível realizar uma transferência para o mesmo benefício");
        }

        if (!amount.isPositive()) {
            throw new InvalidTransferException("O valor da transferência deve ser maior que zero");
        }

        if (!from.hasSufficientBalance(amount)) {
            java.text.NumberFormat formatter = java.text.NumberFormat.getCurrencyInstance(new java.util.Locale("pt", "BR"));
            throw new com.example.backend.domain.exceptions.InsufficientBalanceException(
                "Saldo insuficiente para realizar a operação. Saldo disponível: " + formatter.format(from.getValor().getValue()) + ", Valor solicitado: " + formatter.format(amount.getValue())
            );
        }

        from.debit(amount);
        to.credit(amount);
    }
}


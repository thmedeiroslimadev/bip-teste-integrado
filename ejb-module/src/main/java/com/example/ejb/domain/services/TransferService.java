package com.example.ejb.domain.services;

import com.example.ejb.domain.entities.BeneficioDomain;
import com.example.ejb.domain.exceptions.InvalidTransferException;
import com.example.ejb.domain.valueobjects.Money;

import java.util.Objects;

public class TransferService {

    public void transfer(BeneficioDomain from, BeneficioDomain to, Money amount) {
        validateTransfer(from, to, amount);
        
        from.debit(amount);
        to.credit(amount);
    }

    private void validateTransfer(BeneficioDomain from, BeneficioDomain to, Money amount) {
        Objects.requireNonNull(from, "O benefício de origem é obrigatório");
        Objects.requireNonNull(to, "O benefício de destino é obrigatório");
        Objects.requireNonNull(amount, "O valor da transferência é obrigatório");

        if (!from.hasId() || !to.hasId()) {
            throw new InvalidTransferException("Os benefícios de origem e destino devem estar cadastrados no sistema");
        }

        if (from.getId().equals(to.getId())) {
            throw new InvalidTransferException("Não é possível realizar uma transferência para o mesmo benefício");
        }

        if (!amount.isPositive()) {
            throw new InvalidTransferException("O valor da transferência deve ser maior que zero");
        }
    }
}


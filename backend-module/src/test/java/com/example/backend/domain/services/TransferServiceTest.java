package com.example.backend.domain.services;

import com.example.backend.domain.entities.BeneficioDomain;
import com.example.backend.domain.exceptions.InsufficientBalanceException;
import com.example.backend.domain.exceptions.InvalidTransferException;
import com.example.backend.domain.valueobjects.BeneficioId;
import com.example.backend.domain.valueobjects.Money;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TransferServiceTest {

    private TransferService transferService;

    @BeforeEach
    void setUp() {
        transferService = new TransferService();
    }

    @Test
    void shouldThrowExceptionWhenFromIsNull() {
        BeneficioDomain to = new BeneficioDomain(
            BeneficioId.of(2L),
            "Beneficio Destino",
            "Descricao",
            Money.of(500.00),
            true
        );
        
        assertThrows(NullPointerException.class, () -> {
            transferService.transfer(null, to, Money.of(100.00));
        });
    }

    @Test
    void shouldThrowExceptionWhenToIsNull() {
        BeneficioDomain from = new BeneficioDomain(
            BeneficioId.of(1L),
            "Beneficio Origem",
            "Descricao",
            Money.of(1000.00),
            true
        );
        
        assertThrows(NullPointerException.class, () -> {
            transferService.transfer(from, null, Money.of(100.00));
        });
    }

    @Test
    void shouldThrowExceptionWhenAmountIsNull() {
        BeneficioDomain from = new BeneficioDomain(
            BeneficioId.of(1L),
            "Beneficio Origem",
            "Descricao",
            Money.of(1000.00),
            true
        );
        
        BeneficioDomain to = new BeneficioDomain(
            BeneficioId.of(2L),
            "Beneficio Destino",
            "Descricao",
            Money.of(500.00),
            true
        );
        
        assertThrows(NullPointerException.class, () -> {
            transferService.transfer(from, to, null);
        });
    }

    @Test
    void shouldThrowExceptionWhenFromDoesNotHaveId() {
        BeneficioDomain from = new BeneficioDomain(
            "Beneficio Origem",
            "Descricao",
            Money.of(1000.00)
        );
        
        BeneficioDomain to = new BeneficioDomain(
            BeneficioId.of(2L),
            "Beneficio Destino",
            "Descricao",
            Money.of(500.00),
            true
        );
        
        assertThrows(InvalidTransferException.class, () -> {
            transferService.transfer(from, to, Money.of(100.00));
        });
    }

    @Test
    void shouldThrowExceptionWhenToDoesNotHaveId() {
        BeneficioDomain from = new BeneficioDomain(
            BeneficioId.of(1L),
            "Beneficio Origem",
            "Descricao",
            Money.of(1000.00),
            true
        );
        
        BeneficioDomain to = new BeneficioDomain(
            "Beneficio Destino",
            "Descricao",
            Money.of(500.00)
        );
        
        assertThrows(InvalidTransferException.class, () -> {
            transferService.transfer(from, to, Money.of(100.00));
        });
    }

    @Test
    void shouldThrowExceptionWhenTransferringToSameBeneficio() {
        BeneficioId sameId = BeneficioId.of(1L);
        
        BeneficioDomain from = new BeneficioDomain(
            sameId,
            "Beneficio",
            "Descricao",
            Money.of(1000.00),
            true
        );
        
        BeneficioDomain to = new BeneficioDomain(
            sameId,
            "Beneficio",
            "Descricao",
            Money.of(500.00),
            true
        );
        
        assertThrows(InvalidTransferException.class, () -> {
            transferService.transfer(from, to, Money.of(100.00));
        });
    }

    @Test
    void shouldThrowExceptionWhenAmountIsNotPositive() {
        BeneficioDomain from = new BeneficioDomain(
            BeneficioId.of(1L),
            "Beneficio Origem",
            "Descricao",
            Money.of(1000.00),
            true
        );
        
        BeneficioDomain to = new BeneficioDomain(
            BeneficioId.of(2L),
            "Beneficio Destino",
            "Descricao",
            Money.of(500.00),
            true
        );
        
        assertThrows(InvalidTransferException.class, () -> {
            transferService.transfer(from, to, Money.ZERO);
        });
    }
}


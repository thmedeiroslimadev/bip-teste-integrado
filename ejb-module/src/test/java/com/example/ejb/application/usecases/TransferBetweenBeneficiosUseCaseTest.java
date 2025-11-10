package com.example.ejb.application.usecases;

import com.example.ejb.domain.entities.BeneficioDomain;
import com.example.ejb.domain.exceptions.BeneficioNotFoundException;
import com.example.ejb.domain.exceptions.InsufficientBalanceException;
import com.example.ejb.domain.exceptions.InvalidTransferException;
import com.example.ejb.domain.repositories.BeneficioRepository;
import com.example.ejb.domain.valueobjects.BeneficioId;
import com.example.ejb.domain.valueobjects.Money;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TransferBetweenBeneficiosUseCaseTest {

    @Mock
    private BeneficioRepository repository;

    private TransferBetweenBeneficiosUseCase useCase;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        useCase = new TransferBetweenBeneficiosUseCase(repository);
    }

    @Test
    void shouldTransferSuccessfully() {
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
        
        when(repository.findByIdWithLock(BeneficioId.of(1L))).thenReturn(from);
        when(repository.findByIdWithLock(BeneficioId.of(2L))).thenReturn(to);
        
        useCase.execute(1L, 2L, Money.of(300.00));
        
        assertEquals(Money.of(700.00), from.getValor());
        assertEquals(Money.of(800.00), to.getValor());
        verify(repository, times(1)).update(from);
        verify(repository, times(1)).update(to);
    }

    @Test
    void shouldThrowExceptionWhenFromBeneficioNotFound() {
        when(repository.findByIdWithLock(BeneficioId.of(1L)))
            .thenThrow(new BeneficioNotFoundException(1L));
        
        assertThrows(BeneficioNotFoundException.class, () -> {
            useCase.execute(1L, 2L, Money.of(100.00));
        });
        
        verify(repository, never()).update(any());
    }

    @Test
    void shouldThrowExceptionWhenToBeneficioNotFound() {
        BeneficioDomain from = new BeneficioDomain(
            BeneficioId.of(1L),
            "Beneficio Origem",
            "Descricao",
            Money.of(1000.00),
            true
        );
        
        when(repository.findByIdWithLock(BeneficioId.of(1L))).thenReturn(from);
        when(repository.findByIdWithLock(BeneficioId.of(2L)))
            .thenThrow(new BeneficioNotFoundException(2L));
        
        assertThrows(BeneficioNotFoundException.class, () -> {
            useCase.execute(1L, 2L, Money.of(100.00));
        });
        
        verify(repository, never()).update(any());
    }

    @Test
    void shouldThrowExceptionWhenInsufficientBalance() {
        BeneficioDomain from = new BeneficioDomain(
            BeneficioId.of(1L),
            "Beneficio Origem",
            "Descricao",
            Money.of(100.00),
            true
        );
        
        BeneficioDomain to = new BeneficioDomain(
            BeneficioId.of(2L),
            "Beneficio Destino",
            "Descricao",
            Money.of(500.00),
            true
        );
        
        when(repository.findByIdWithLock(BeneficioId.of(1L))).thenReturn(from);
        when(repository.findByIdWithLock(BeneficioId.of(2L))).thenReturn(to);
        
        assertThrows(InsufficientBalanceException.class, () -> {
            useCase.execute(1L, 2L, Money.of(200.00));
        });
        
        verify(repository, never()).update(any());
    }

    @Test
    void shouldThrowExceptionWhenTransferringToSameBeneficio() {
        BeneficioId sameId = BeneficioId.of(1L);
        
        BeneficioDomain beneficio = new BeneficioDomain(
            sameId,
            "Beneficio",
            "Descricao",
            Money.of(1000.00),
            true
        );
        
        when(repository.findByIdWithLock(sameId)).thenReturn(beneficio);
        
        assertThrows(InvalidTransferException.class, () -> {
            useCase.execute(1L, 1L, Money.of(100.00));
        });
        
        verify(repository, never()).update(any());
    }

    @Test
    void shouldCallRepositoryWithOptimisticLock() {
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
        
        when(repository.findByIdWithLock(BeneficioId.of(1L))).thenReturn(from);
        when(repository.findByIdWithLock(BeneficioId.of(2L))).thenReturn(to);
        
        useCase.execute(1L, 2L, Money.of(100.00));
        
        verify(repository, times(1)).findByIdWithLock(BeneficioId.of(1L));
        verify(repository, times(1)).findByIdWithLock(BeneficioId.of(2L));
    }
}


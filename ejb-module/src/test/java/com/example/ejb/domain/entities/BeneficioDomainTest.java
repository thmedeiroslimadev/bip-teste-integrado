package com.example.ejb.domain.entities;

import com.example.ejb.domain.exceptions.InsufficientBalanceException;
import com.example.ejb.domain.exceptions.InvalidTransferException;
import com.example.ejb.domain.valueobjects.BeneficioId;
import com.example.ejb.domain.valueobjects.Money;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BeneficioDomainTest {

    @Test
    void shouldCreateBeneficioWithValidData() {
        Money valor = Money.of(1000.00);
        
        BeneficioDomain beneficio = new BeneficioDomain("Plano Saude", "Descricao", valor);
        
        assertEquals("Plano Saude", beneficio.getNome());
        assertEquals("Descricao", beneficio.getDescricao());
        assertEquals(valor, beneficio.getValor());
        assertTrue(beneficio.isAtivo());
    }

    @Test
    void shouldCreateBeneficioWithId() {
        BeneficioId id = BeneficioId.of(1L);
        Money valor = Money.of(1000.00);
        
        BeneficioDomain beneficio = new BeneficioDomain(id, "Plano Saude", "Descricao", valor, true);
        
        assertEquals(id, beneficio.getId());
        assertTrue(beneficio.hasId());
    }

    @Test
    void shouldThrowExceptionWhenNomeIsNull() {
        Money valor = Money.of(1000.00);
        
        assertThrows(IllegalArgumentException.class, () -> {
            new BeneficioDomain(null, "Descricao", valor);
        });
    }

    @Test
    void shouldThrowExceptionWhenNomeIsEmpty() {
        Money valor = Money.of(1000.00);
        
        assertThrows(IllegalArgumentException.class, () -> {
            new BeneficioDomain("", "Descricao", valor);
        });
    }

    @Test
    void shouldThrowExceptionWhenNomeIsTooShort() {
        Money valor = Money.of(1000.00);
        
        assertThrows(IllegalArgumentException.class, () -> {
            new BeneficioDomain("AB", "Descricao", valor);
        });
    }

    @Test
    void shouldThrowExceptionWhenNomeIsTooLong() {
        Money valor = Money.of(1000.00);
        String nomeLongo = "A".repeat(101);
        
        assertThrows(IllegalArgumentException.class, () -> {
            new BeneficioDomain(nomeLongo, "Descricao", valor);
        });
    }

    @Test
    void shouldThrowExceptionWhenDescricaoIsTooLong() {
        Money valor = Money.of(1000.00);
        String descricaoLonga = "A".repeat(256);
        
        assertThrows(IllegalArgumentException.class, () -> {
            new BeneficioDomain("Plano Saude", descricaoLonga, valor);
        });
    }

    @Test
    void shouldThrowExceptionWhenValorIsNull() {
        assertThrows(NullPointerException.class, () -> {
            new BeneficioDomain("Plano Saude", "Descricao", null);
        });
    }

    @Test
    void shouldThrowExceptionWhenValorIsNegative() {
        Money valorNegativo = Money.of(-100.00);
        
        assertThrows(IllegalArgumentException.class, () -> {
            new BeneficioDomain("Plano Saude", "Descricao", valorNegativo);
        });
    }

    @Test
    void shouldDebitSuccessfullyWhenSufficientBalance() {
        Money valorInicial = Money.of(1000.00);
        BeneficioDomain beneficio = new BeneficioDomain("Plano Saude", "Descricao", valorInicial);
        
        Money valorDebito = Money.of(300.00);
        beneficio.debit(valorDebito);
        
        assertEquals(Money.of(700.00), beneficio.getValor());
    }

    @Test
    void shouldThrowExceptionWhenDebitingMoreThanBalance() {
        Money valorInicial = Money.of(100.00);
        BeneficioDomain beneficio = new BeneficioDomain("Plano Saude", "Descricao", valorInicial);
        
        Money valorDebito = Money.of(200.00);
        
        assertThrows(InsufficientBalanceException.class, () -> {
            beneficio.debit(valorDebito);
        });
    }

    @Test
    void shouldThrowExceptionWhenDebitingNullAmount() {
        Money valorInicial = Money.of(1000.00);
        BeneficioDomain beneficio = new BeneficioDomain("Plano Saude", "Descricao", valorInicial);
        
        assertThrows(NullPointerException.class, () -> {
            beneficio.debit(null);
        });
    }

    @Test
    void shouldThrowExceptionWhenDebitingNonPositiveAmount() {
        Money valorInicial = Money.of(1000.00);
        BeneficioDomain beneficio = new BeneficioDomain("Plano Saude", "Descricao", valorInicial);
        
        assertThrows(InvalidTransferException.class, () -> {
            beneficio.debit(Money.ZERO);
        });
    }

    @Test
    void shouldCreditSuccessfully() {
        Money valorInicial = Money.of(1000.00);
        BeneficioDomain beneficio = new BeneficioDomain("Plano Saude", "Descricao", valorInicial);
        
        Money valorCredito = Money.of(500.00);
        beneficio.credit(valorCredito);
        
        assertEquals(Money.of(1500.00), beneficio.getValor());
    }

    @Test
    void shouldThrowExceptionWhenCreditingNullAmount() {
        Money valorInicial = Money.of(1000.00);
        BeneficioDomain beneficio = new BeneficioDomain("Plano Saude", "Descricao", valorInicial);
        
        assertThrows(NullPointerException.class, () -> {
            beneficio.credit(null);
        });
    }

    @Test
    void shouldThrowExceptionWhenCreditingNonPositiveAmount() {
        Money valorInicial = Money.of(1000.00);
        BeneficioDomain beneficio = new BeneficioDomain("Plano Saude", "Descricao", valorInicial);
        
        assertThrows(InvalidTransferException.class, () -> {
            beneficio.credit(Money.of(-100.00));
        });
    }

    @Test
    void shouldActivateBeneficio() {
        Money valor = Money.of(1000.00);
        BeneficioDomain beneficio = new BeneficioDomain("Plano Saude", "Descricao", valor);
        
        beneficio.deactivate();
        assertFalse(beneficio.isAtivo());
        
        beneficio.activate();
        assertTrue(beneficio.isAtivo());
    }

    @Test
    void shouldDeactivateBeneficio() {
        Money valor = Money.of(1000.00);
        BeneficioDomain beneficio = new BeneficioDomain("Plano Saude", "Descricao", valor);
        
        beneficio.deactivate();
        
        assertFalse(beneficio.isAtivo());
    }

    @Test
    void shouldUpdateInfo() {
        Money valor = Money.of(1000.00);
        BeneficioDomain beneficio = new BeneficioDomain("Plano Saude", "Descricao", valor);
        
        beneficio.updateInfo("Novo Nome", "Nova Descricao");
        
        assertEquals("Novo Nome", beneficio.getNome());
        assertEquals("Nova Descricao", beneficio.getDescricao());
    }

    @Test
    void shouldCheckSufficientBalance() {
        Money valorInicial = Money.of(1000.00);
        BeneficioDomain beneficio = new BeneficioDomain("Plano Saude", "Descricao", valorInicial);
        
        assertTrue(beneficio.hasSufficientBalance(Money.of(500.00)));
        assertTrue(beneficio.hasSufficientBalance(Money.of(1000.00)));
        assertFalse(beneficio.hasSufficientBalance(Money.of(1500.00)));
    }

    @Test
    void shouldBeEqualWhenIdsAreEqual() {
        BeneficioId id = BeneficioId.of(1L);
        Money valor = Money.of(1000.00);
        
        BeneficioDomain beneficio1 = new BeneficioDomain(id, "Nome1", "Desc1", valor, true);
        BeneficioDomain beneficio2 = new BeneficioDomain(id, "Nome2", "Desc2", valor, true);
        
        assertEquals(beneficio1, beneficio2);
        assertEquals(beneficio1.hashCode(), beneficio2.hashCode());
    }

    @Test
    void shouldNotBeEqualWhenIdsAreDifferent() {
        Money valor = Money.of(1000.00);
        
        BeneficioDomain beneficio1 = new BeneficioDomain(BeneficioId.of(1L), "Nome", "Desc", valor, true);
        BeneficioDomain beneficio2 = new BeneficioDomain(BeneficioId.of(2L), "Nome", "Desc", valor, true);
        
        assertNotEquals(beneficio1, beneficio2);
    }

    @Test
    void shouldTrimNome() {
        Money valor = Money.of(1000.00);
        BeneficioDomain beneficio = new BeneficioDomain("  Plano Saude  ", "Descricao", valor);
        
        assertEquals("Plano Saude", beneficio.getNome());
    }

    @Test
    void shouldAcceptNullDescricao() {
        Money valor = Money.of(1000.00);
        BeneficioDomain beneficio = new BeneficioDomain("Plano Saude", null, valor);
        
        assertNull(beneficio.getDescricao());
    }

    @Test
    void shouldConvertToStringCorrectly() {
        BeneficioId id = BeneficioId.of(1L);
        Money valor = Money.of(1000.00);
        BeneficioDomain beneficio = new BeneficioDomain(id, "Plano Saude", "Descricao", valor, true);
        
        String resultado = beneficio.toString();
        
        assertTrue(resultado.contains("1"));
        assertTrue(resultado.contains("Plano Saude"));
        assertTrue(resultado.contains("1000"));
        assertTrue(resultado.contains("true"));
    }
}


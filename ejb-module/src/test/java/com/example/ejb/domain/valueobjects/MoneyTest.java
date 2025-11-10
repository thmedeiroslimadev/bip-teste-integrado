package com.example.ejb.domain.valueobjects;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class MoneyTest {

    @Test
    void shouldCreateMoneyWithValidValue() {
        Money money = Money.of(new BigDecimal("100.00"));
        
        assertEquals(new BigDecimal("100.00"), money.getValue());
    }

    @Test
    void shouldCreateMoneyFromDouble() {
        Money money = Money.of(100.50);
        
        assertEquals(new BigDecimal("100.50"), money.getValue());
    }

    @Test
    void shouldCreateMoneyFromString() {
        Money money = Money.of("250.75");
        
        assertEquals(new BigDecimal("250.75"), money.getValue());
    }

    @Test
    void shouldThrowExceptionWhenValueIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            Money.of((BigDecimal) null);
        });
    }

    @Test
    void shouldReturnZeroConstant() {
        Money zero = Money.ZERO;
        
        assertTrue(zero.isZero());
        assertEquals(new BigDecimal("0.00"), zero.getValue());
    }

    @Test
    void shouldAddTwoMoneyValues() {
        Money money1 = Money.of(100.00);
        Money money2 = Money.of(50.00);
        
        Money result = money1.add(money2);
        
        assertEquals(new BigDecimal("150.00"), result.getValue());
    }

    @Test
    void shouldSubtractTwoMoneyValues() {
        Money money1 = Money.of(100.00);
        Money money2 = Money.of(30.00);
        
        Money result = money1.subtract(money2);
        
        assertEquals(new BigDecimal("70.00"), result.getValue());
    }

    @Test
    void shouldIdentifyPositiveValue() {
        Money money = Money.of(50.00);
        
        assertTrue(money.isPositive());
        assertFalse(money.isNegative());
        assertFalse(money.isZero());
    }

    @Test
    void shouldIdentifyNegativeValue() {
        Money money = Money.of(-50.00);
        
        assertTrue(money.isNegative());
        assertFalse(money.isPositive());
        assertFalse(money.isZero());
    }

    @Test
    void shouldIdentifyZeroValue() {
        Money money = Money.of(0.00);
        
        assertTrue(money.isZero());
        assertFalse(money.isPositive());
        assertFalse(money.isNegative());
    }

    @Test
    void shouldCompareGreaterThan() {
        Money money1 = Money.of(100.00);
        Money money2 = Money.of(50.00);
        
        assertTrue(money1.isGreaterThan(money2));
        assertFalse(money2.isGreaterThan(money1));
    }

    @Test
    void shouldCompareGreaterThanOrEqual() {
        Money money1 = Money.of(100.00);
        Money money2 = Money.of(100.00);
        Money money3 = Money.of(50.00);
        
        assertTrue(money1.isGreaterThanOrEqual(money2));
        assertTrue(money1.isGreaterThanOrEqual(money3));
        assertFalse(money3.isGreaterThanOrEqual(money1));
    }

    @Test
    void shouldCompareLessThan() {
        Money money1 = Money.of(50.00);
        Money money2 = Money.of(100.00);
        
        assertTrue(money1.isLessThan(money2));
        assertFalse(money2.isLessThan(money1));
    }

    @Test
    void shouldBeImmutable() {
        Money money1 = Money.of(100.00);
        Money money2 = money1.add(Money.of(50.00));
        
        assertEquals(new BigDecimal("100.00"), money1.getValue());
        assertEquals(new BigDecimal("150.00"), money2.getValue());
        assertNotSame(money1, money2);
    }

    @Test
    void shouldRoundToTwoDecimalPlaces() {
        Money money = Money.of(new BigDecimal("100.999"));
        
        assertEquals(new BigDecimal("101.00"), money.getValue());
    }

    @Test
    void shouldBeEqualWhenValuesAreEqual() {
        Money money1 = Money.of(100.00);
        Money money2 = Money.of(100.00);
        
        assertEquals(money1, money2);
        assertEquals(money1.hashCode(), money2.hashCode());
    }

    @Test
    void shouldNotBeEqualWhenValuesAreDifferent() {
        Money money1 = Money.of(100.00);
        Money money2 = Money.of(50.00);
        
        assertNotEquals(money1, money2);
    }

    @Test
    void shouldCompareTo() {
        Money money1 = Money.of(50.00);
        Money money2 = Money.of(100.00);
        Money money3 = Money.of(50.00);
        
        assertTrue(money1.compareTo(money2) < 0);
        assertTrue(money2.compareTo(money1) > 0);
        assertEquals(0, money1.compareTo(money3));
    }

    @Test
    void shouldThrowExceptionWhenAddingNull() {
        Money money = Money.of(100.00);
        
        assertThrows(NullPointerException.class, () -> {
            money.add(null);
        });
    }

    @Test
    void shouldThrowExceptionWhenSubtractingNull() {
        Money money = Money.of(100.00);
        
        assertThrows(NullPointerException.class, () -> {
            money.subtract(null);
        });
    }

    @Test
    void shouldConvertToStringCorrectly() {
        Money money = Money.of(100.50);
        
        assertEquals("100.50", money.toString());
    }
}


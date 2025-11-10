package com.example.ejb.domain.valueobjects;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public final class Money implements Serializable, Comparable<Money> {

    private static final long serialVersionUID = 1L;
    
    public static final Money ZERO = new Money(BigDecimal.ZERO);
    
    private final BigDecimal value;

    private Money(BigDecimal value) {
        if (value == null) {
            throw new IllegalArgumentException("O valor monetário é obrigatório e não pode ser nulo");
        }
        this.value = value.setScale(2, RoundingMode.HALF_UP);
    }

    public static Money of(BigDecimal value) {
        if (value == null) {
            throw new IllegalArgumentException("O valor monetário é obrigatório e não pode ser nulo");
        }
        if (value.compareTo(BigDecimal.ZERO) == 0) {
            return ZERO;
        }
        return new Money(value);
    }

    public static Money of(double value) {
        return of(BigDecimal.valueOf(value));
    }

    public static Money of(String value) {
        return of(new BigDecimal(value));
    }

    public Money add(Money other) {
        Objects.requireNonNull(other, "O valor a ser adicionado é obrigatório");
        return new Money(this.value.add(other.value));
    }

    public Money subtract(Money other) {
        Objects.requireNonNull(other, "O valor a ser subtraído é obrigatório");
        return new Money(this.value.subtract(other.value));
    }

    public boolean isPositive() {
        return value.compareTo(BigDecimal.ZERO) > 0;
    }

    public boolean isNegative() {
        return value.compareTo(BigDecimal.ZERO) < 0;
    }

    public boolean isZero() {
        return value.compareTo(BigDecimal.ZERO) == 0;
    }

    public boolean isGreaterThan(Money other) {
        Objects.requireNonNull(other, "O valor de comparação é obrigatório");
        return this.value.compareTo(other.value) > 0;
    }

    public boolean isGreaterThanOrEqual(Money other) {
        Objects.requireNonNull(other, "O valor de comparação é obrigatório");
        return this.value.compareTo(other.value) >= 0;
    }

    public boolean isLessThan(Money other) {
        Objects.requireNonNull(other, "O valor de comparação é obrigatório");
        return this.value.compareTo(other.value) < 0;
    }

    public BigDecimal getValue() {
        return value;
    }

    @Override
    public int compareTo(Money other) {
        Objects.requireNonNull(other, "O valor de comparação é obrigatório");
        return this.value.compareTo(other.value);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Money money = (Money) obj;
        return value.compareTo(money.value) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}


package com.example.backend.domain.valueobjects;

import java.io.Serializable;
import java.util.Objects;

public final class BeneficioId implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private final Long value;

    private BeneficioId(Long value) {
        if (value == null || value <= 0) {
            throw new IllegalArgumentException("O ID do benefício deve ser um número positivo maior que zero");
        }
        this.value = value;
    }

    public static BeneficioId of(Long value) {
        return new BeneficioId(value);
    }

    public Long getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BeneficioId that = (BeneficioId) o;
        return Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value.toString();
    }
}


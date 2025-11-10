package com.example.ejb.domain.valueobjects;

import java.io.Serializable;
import java.util.Objects;

public final class BeneficioId implements Serializable {

    private static final long serialVersionUID = 1L;
    
    private final Long value;

    private BeneficioId(Long value) {
        if (value == null) {
            throw new IllegalArgumentException("ID do benefício não pode ser nulo");
        }
        if (value <= 0) {
            throw new IllegalArgumentException("ID do benefício deve ser positivo");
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
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        BeneficioId that = (BeneficioId) obj;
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


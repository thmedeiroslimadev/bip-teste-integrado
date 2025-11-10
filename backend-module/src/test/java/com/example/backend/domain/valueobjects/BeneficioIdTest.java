package com.example.backend.domain.valueobjects;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BeneficioIdTest {

    @Test
    void shouldCreateBeneficioIdWithValidValue() {
        BeneficioId id = BeneficioId.of(1L);
        
        assertEquals(1L, id.getValue());
    }

    @Test
    void shouldThrowExceptionWhenValueIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            BeneficioId.of(null);
        });
    }

    @Test
    void shouldThrowExceptionWhenValueIsZero() {
        assertThrows(IllegalArgumentException.class, () -> {
            BeneficioId.of(0L);
        });
    }

    @Test
    void shouldThrowExceptionWhenValueIsNegative() {
        assertThrows(IllegalArgumentException.class, () -> {
            BeneficioId.of(-1L);
        });
    }

    @Test
    void shouldBeEqualWhenValuesAreEqual() {
        BeneficioId id1 = BeneficioId.of(1L);
        BeneficioId id2 = BeneficioId.of(1L);
        
        assertEquals(id1, id2);
        assertEquals(id1.hashCode(), id2.hashCode());
    }

    @Test
    void shouldNotBeEqualWhenValuesAreDifferent() {
        BeneficioId id1 = BeneficioId.of(1L);
        BeneficioId id2 = BeneficioId.of(2L);
        
        assertNotEquals(id1, id2);
    }

    @Test
    void shouldConvertToStringCorrectly() {
        BeneficioId id = BeneficioId.of(123L);
        
        assertEquals("123", id.toString());
    }

    @Test
    void shouldBeSerializable() {
        BeneficioId id = BeneficioId.of(1L);
        
        assertInstanceOf(java.io.Serializable.class, id);
    }
}


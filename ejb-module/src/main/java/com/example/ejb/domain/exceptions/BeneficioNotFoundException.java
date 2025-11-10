package com.example.ejb.domain.exceptions;

public class BeneficioNotFoundException extends RuntimeException {
    
    private static final long serialVersionUID = 1L;

    public BeneficioNotFoundException(String message) {
        super(message);
    }

    public BeneficioNotFoundException(Long id) {
        super(String.format("Benefício com ID %d não foi encontrado no sistema", id));
    }
}


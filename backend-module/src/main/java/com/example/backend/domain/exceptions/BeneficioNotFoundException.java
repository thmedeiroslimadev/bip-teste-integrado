package com.example.backend.domain.exceptions;

public class BeneficioNotFoundException extends RuntimeException {
    
    public BeneficioNotFoundException(Long id) {
        super(String.format("Benefício com ID %d não foi encontrado no sistema", id));
    }
    
    public BeneficioNotFoundException(String message) {
        super(message);
    }
}


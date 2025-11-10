package com.example.ejb;

public class BeneficioNotFoundException extends com.example.ejb.domain.exceptions.BeneficioNotFoundException {
    
    private static final long serialVersionUID = 1L;

    public BeneficioNotFoundException(String message) {
        super(message);
    }

    public BeneficioNotFoundException(Long id) {
        super(id);
    }
}


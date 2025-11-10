package com.example.ejb.application.usecases;

import com.example.ejb.domain.entities.BeneficioDomain;
import com.example.ejb.domain.repositories.BeneficioRepository;

public class SaveBeneficioUseCase {

    private final BeneficioRepository repository;

    public SaveBeneficioUseCase(BeneficioRepository repository) {
        this.repository = repository;
    }

    public BeneficioDomain execute(BeneficioDomain beneficio) {
        if (beneficio == null) {
            throw new IllegalArgumentException("Benefício não pode ser nulo");
        }
        
        return repository.save(beneficio);
    }
}


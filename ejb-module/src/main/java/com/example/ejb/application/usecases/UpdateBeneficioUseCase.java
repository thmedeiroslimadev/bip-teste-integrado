package com.example.ejb.application.usecases;

import com.example.ejb.domain.entities.BeneficioDomain;
import com.example.ejb.domain.repositories.BeneficioRepository;

public class UpdateBeneficioUseCase {

    private final BeneficioRepository repository;

    public UpdateBeneficioUseCase(BeneficioRepository repository) {
        this.repository = repository;
    }

    public BeneficioDomain execute(BeneficioDomain beneficio) {
        if (beneficio == null) {
            throw new IllegalArgumentException("Benefício não pode ser nulo");
        }
        
        if (!beneficio.hasId()) {
            throw new IllegalArgumentException("Benefício deve ter um ID para ser atualizado");
        }
        
        return repository.update(beneficio);
    }
}


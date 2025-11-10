package com.example.ejb.application.usecases;

import com.example.ejb.domain.entities.BeneficioDomain;
import com.example.ejb.domain.exceptions.BeneficioNotFoundException;
import com.example.ejb.domain.repositories.BeneficioRepository;
import com.example.ejb.domain.valueobjects.BeneficioId;

public class FindBeneficioByIdUseCase {

    private final BeneficioRepository repository;

    public FindBeneficioByIdUseCase(BeneficioRepository repository) {
        this.repository = repository;
    }

    public BeneficioDomain execute(Long id) {
        BeneficioId beneficioId = BeneficioId.of(id);
        
        return repository.findById(beneficioId)
            .orElseThrow(() -> new BeneficioNotFoundException(id));
    }
}


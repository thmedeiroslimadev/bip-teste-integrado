package com.example.ejb.application.usecases;

import com.example.ejb.domain.entities.BeneficioDomain;
import com.example.ejb.domain.repositories.BeneficioRepository;

import java.util.List;

public class FindAllBeneficiosUseCase {

    private final BeneficioRepository repository;

    public FindAllBeneficiosUseCase(BeneficioRepository repository) {
        this.repository = repository;
    }

    public List<BeneficioDomain> execute() {
        return repository.findAll();
    }
}


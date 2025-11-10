package com.example.ejb.domain.repositories;

import com.example.ejb.domain.entities.BeneficioDomain;
import com.example.ejb.domain.valueobjects.BeneficioId;

import java.util.List;
import java.util.Optional;

public interface BeneficioRepository {
    
    BeneficioDomain save(BeneficioDomain beneficio);
    
    BeneficioDomain update(BeneficioDomain beneficio);
    
    Optional<BeneficioDomain> findById(BeneficioId id);
    
    List<BeneficioDomain> findAll();
    
    BeneficioDomain findByIdWithLock(BeneficioId id);
}


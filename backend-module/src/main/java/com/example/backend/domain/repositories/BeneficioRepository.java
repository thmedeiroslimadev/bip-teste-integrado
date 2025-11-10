package com.example.backend.domain.repositories;

import com.example.backend.domain.entities.BeneficioDomain;

import java.util.List;
import java.util.Optional;

public interface BeneficioRepository {
    
    List<BeneficioDomain> findAll();
    
    Optional<BeneficioDomain> findById(Long id);
    
    BeneficioDomain save(BeneficioDomain beneficio);
    
    BeneficioDomain update(BeneficioDomain beneficio);
    
    void transfer(Long fromId, Long toId, java.math.BigDecimal amount);
    
    boolean isAvailable();
}


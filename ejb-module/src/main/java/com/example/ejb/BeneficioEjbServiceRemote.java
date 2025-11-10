package com.example.ejb;

import jakarta.ejb.Remote;
import java.math.BigDecimal;
import java.util.List;

@Remote
public interface BeneficioEjbServiceRemote {
    
    void transfer(Long fromId, Long toId, BigDecimal amount);
    
    Beneficio findById(Long id);
    
    List<Beneficio> findAll();
    
    Beneficio save(Beneficio beneficio);
    
    Beneficio update(Beneficio beneficio);
}


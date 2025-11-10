package com.example.backend.application.usecases;

import com.example.backend.application.dto.BeneficioResponseDTO;
import com.example.backend.application.mapper.BeneficioMapper;
import com.example.backend.domain.exceptions.BeneficioNotFoundException;
import com.example.backend.domain.repositories.BeneficioRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class GetBeneficioByIdUseCase {
    
    private final BeneficioRepository repository;

    public GetBeneficioByIdUseCase(BeneficioRepository repository) {
        this.repository = repository;
    }

    public BeneficioResponseDTO execute(Long id) {
        log.info("Executando GetBeneficioByIdUseCase: ID={}", id);
        
        var beneficio = repository.findById(id)
            .orElseThrow(() -> {
                log.warn("Benefício não encontrado: ID={}", id);
                return new BeneficioNotFoundException(id);
            });
        
        log.info("GetBeneficioByIdUseCase concluído: ID={}, Nome={}", 
            beneficio.getId(), beneficio.getNome());
        
        return BeneficioMapper.toResponseDTO(beneficio);
    }
}


package com.example.backend.application.usecases;

import com.example.backend.application.dto.BeneficioResponseDTO;
import com.example.backend.application.dto.CreateBeneficioRequestDTO;
import com.example.backend.application.mapper.BeneficioMapper;
import com.example.backend.domain.repositories.BeneficioRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class CreateBeneficioUseCase {
    
    private final BeneficioRepository repository;

    public CreateBeneficioUseCase(BeneficioRepository repository) {
        this.repository = repository;
    }

    public BeneficioResponseDTO execute(CreateBeneficioRequestDTO requestDTO) {
        log.info("Executando CreateBeneficioUseCase: Nome={}, Valor={}", 
            requestDTO.getNome(), requestDTO.getValor());
        
        var beneficioDomain = BeneficioMapper.toDomain(requestDTO);
        
        var savedBeneficio = repository.save(beneficioDomain);
        
        log.info("CreateBeneficioUseCase concluído: ID={}, Nome={}", 
            savedBeneficio.getId(), savedBeneficio.getNome());
        
        return BeneficioMapper.toResponseDTO(savedBeneficio);
    }
}


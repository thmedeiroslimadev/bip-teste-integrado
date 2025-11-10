package com.example.backend.application.usecases;

import com.example.backend.application.dto.BeneficioResponseDTO;
import com.example.backend.application.mapper.BeneficioMapper;
import com.example.backend.domain.repositories.BeneficioRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class ListAllBeneficiosUseCase {
    
    private final BeneficioRepository repository;

    public ListAllBeneficiosUseCase(BeneficioRepository repository) {
        this.repository = repository;
    }

    public List<BeneficioResponseDTO> execute() {
        log.info("Executando ListAllBeneficiosUseCase");
        long startTime = System.currentTimeMillis();
        
        var beneficios = repository.findAll();
        var response = BeneficioMapper.toResponseDTOList(beneficios);
        
        long duration = System.currentTimeMillis() - startTime;
        log.info("ListAllBeneficiosUseCase concluído: {} benefícios retornados em {}ms", 
            response.size(), duration);
        
        return response;
    }
}


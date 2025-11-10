package com.example.backend.application.usecases;

import com.example.backend.application.dto.TransferRequestDTO;
import com.example.backend.application.dto.TransferResponseDTO;
import com.example.backend.domain.exceptions.BeneficioNotFoundException;
import com.example.backend.domain.exceptions.InvalidTransferException;
import com.example.backend.domain.repositories.BeneficioRepository;
import com.example.backend.domain.valueobjects.Money;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Slf4j
@Service
public class TransferBetweenBeneficiosUseCase {
    
    private final BeneficioRepository repository;

    public TransferBetweenBeneficiosUseCase(BeneficioRepository repository) {
        this.repository = repository;
    }

    public TransferResponseDTO execute(TransferRequestDTO requestDTO) {
        log.info("Executando TransferBetweenBeneficiosUseCase: De ID={} para ID={}, Valor={}", 
            requestDTO.getFromId(), requestDTO.getToId(), requestDTO.getAmount());
        
        long startTime = System.currentTimeMillis();
        
        if (requestDTO.getFromId() == null || requestDTO.getToId() == null) {
            throw new IllegalArgumentException("Os IDs de origem e destino são obrigatórios");
        }
        
        if (requestDTO.getFromId().equals(requestDTO.getToId())) {
            throw new InvalidTransferException("Não é possível realizar uma transferência para o mesmo benefício");
        }
        
        Money amount = Money.of(requestDTO.getAmount());
        
        if (!amount.isPositive()) {
            throw new InvalidTransferException("O valor da transferência deve ser maior que zero");
        }
        
        var beneficioOrigem = repository.findById(requestDTO.getFromId())
            .orElseThrow(() -> new BeneficioNotFoundException(requestDTO.getFromId()));
        
        var beneficioDestino = repository.findById(requestDTO.getToId())
            .orElseThrow(() -> new BeneficioNotFoundException(requestDTO.getToId()));
        
        BigDecimal saldoAntesOrigem = beneficioOrigem.getValor().getValue();
        BigDecimal saldoAntesDestino = beneficioDestino.getValor().getValue();
        
        log.debug("Saldos antes: Origem ID={} Saldo={}, Destino ID={} Saldo={}", 
            requestDTO.getFromId(), saldoAntesOrigem, requestDTO.getToId(), saldoAntesDestino);
        
        repository.transfer(requestDTO.getFromId(), requestDTO.getToId(), requestDTO.getAmount());
        
        var beneficioOrigemAtualizado = repository.findById(requestDTO.getFromId())
            .orElseThrow(() -> new BeneficioNotFoundException(requestDTO.getFromId()));
        
        var beneficioDestinoAtualizado = repository.findById(requestDTO.getToId())
            .orElseThrow(() -> new BeneficioNotFoundException(requestDTO.getToId()));
        
        var transferenciaInfo = new TransferResponseDTO.TransferenciaInfo(
            requestDTO.getFromId(),
            requestDTO.getToId(),
            requestDTO.getAmount()
        );
        
        var origemInfo = new TransferResponseDTO.BeneficioSaldoInfo(
            beneficioOrigemAtualizado.getId().getValue(),
            beneficioOrigemAtualizado.getNome(),
            saldoAntesOrigem,
            beneficioOrigemAtualizado.getValor().getValue()
        );
        
        var destinoInfo = new TransferResponseDTO.BeneficioSaldoInfo(
            beneficioDestinoAtualizado.getId().getValue(),
            beneficioDestinoAtualizado.getNome(),
            saldoAntesDestino,
            beneficioDestinoAtualizado.getValor().getValue()
        );
        
        long duration = System.currentTimeMillis() - startTime;
        
        log.info("TransferBetweenBeneficiosUseCase concluído em {}ms: De ID={} ({}->{}), Para ID={} ({}->{}), Valor={}", 
            duration,
            requestDTO.getFromId(), saldoAntesOrigem, beneficioOrigemAtualizado.getValor().getValue(),
            requestDTO.getToId(), saldoAntesDestino, beneficioDestinoAtualizado.getValor().getValue(),
            requestDTO.getAmount());
        
        return new TransferResponseDTO(
            "Transferência realizada com sucesso",
            transferenciaInfo,
            origemInfo,
            destinoInfo
        );
    }
}


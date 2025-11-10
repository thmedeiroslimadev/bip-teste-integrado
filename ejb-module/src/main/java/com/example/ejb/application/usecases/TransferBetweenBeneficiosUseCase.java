package com.example.ejb.application.usecases;

import com.example.ejb.domain.entities.BeneficioDomain;
import com.example.ejb.domain.repositories.BeneficioRepository;
import com.example.ejb.domain.services.TransferService;
import com.example.ejb.domain.valueobjects.BeneficioId;
import com.example.ejb.domain.valueobjects.Money;

public class TransferBetweenBeneficiosUseCase {

    private final BeneficioRepository repository;
    private final TransferService transferService;

    public TransferBetweenBeneficiosUseCase(BeneficioRepository repository) {
        this.repository = repository;
        this.transferService = new TransferService();
    }

    public void execute(Long fromId, Long toId, Money amount) {
        BeneficioId fromBeneficioId = BeneficioId.of(fromId);
        BeneficioId toBeneficioId = BeneficioId.of(toId);

        BeneficioDomain from = repository.findByIdWithLock(fromBeneficioId);
        BeneficioDomain to = repository.findByIdWithLock(toBeneficioId);

        transferService.transfer(from, to, amount);

        repository.update(from);
        repository.update(to);
    }
}


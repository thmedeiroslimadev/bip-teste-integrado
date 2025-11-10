package com.example.ejb;

import com.example.ejb.application.usecases.*;
import com.example.ejb.domain.entities.BeneficioDomain;
import com.example.ejb.domain.repositories.BeneficioRepository;
import com.example.ejb.domain.valueobjects.Money;
import com.example.ejb.infrastructure.persistence.BeneficioMapper;
import com.example.ejb.infrastructure.persistence.JpaBeneficioRepository;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Stateless
public class BeneficioEjbService implements BeneficioEjbServiceRemote {

    @PersistenceContext
    private EntityManager em;

    private BeneficioRepository getRepository() {
        return new JpaBeneficioRepository(em);
    }

    @Override
    public void transfer(Long fromId, Long toId, BigDecimal amount) {
        BeneficioRepository repository = getRepository();
        TransferBetweenBeneficiosUseCase useCase = new TransferBetweenBeneficiosUseCase(repository);
        
        Money moneyAmount = Money.of(amount);
        useCase.execute(fromId, toId, moneyAmount);
    }

    @Override
    public Beneficio findById(Long id) {
        BeneficioRepository repository = getRepository();
        FindBeneficioByIdUseCase useCase = new FindBeneficioByIdUseCase(repository);
        
        BeneficioDomain domain = useCase.execute(id);
        return convertToLegacyBeneficio(domain);
    }

    @Override
    public List<Beneficio> findAll() {
        BeneficioRepository repository = getRepository();
        FindAllBeneficiosUseCase useCase = new FindAllBeneficiosUseCase(repository);
        
        List<BeneficioDomain> domains = useCase.execute();
        return domains.stream()
            .map(this::convertToLegacyBeneficio)
            .collect(Collectors.toList());
    }

    @Override
    public Beneficio save(Beneficio beneficio) {
        BeneficioRepository repository = getRepository();
        SaveBeneficioUseCase useCase = new SaveBeneficioUseCase(repository);
        
        BeneficioDomain domain = convertFromLegacyBeneficio(beneficio);
        BeneficioDomain saved = useCase.execute(domain);
        
        return convertToLegacyBeneficio(saved);
    }

    @Override
    public Beneficio update(Beneficio beneficio) {
        BeneficioRepository repository = getRepository();
        UpdateBeneficioUseCase useCase = new UpdateBeneficioUseCase(repository);
        
        BeneficioDomain domain = convertFromLegacyBeneficio(beneficio);
        BeneficioDomain updated = useCase.execute(domain);
        
        return convertToLegacyBeneficio(updated);
    }

    private Beneficio convertToLegacyBeneficio(BeneficioDomain domain) {
        Beneficio legacy = new Beneficio();
        
        if (domain.getId() != null) {
            legacy.setId(domain.getId().getValue());
        }
        
        legacy.setNome(domain.getNome());
        legacy.setDescricao(domain.getDescricao());
        legacy.setValor(domain.getValor().getValue());
        legacy.setAtivo(domain.isAtivo());
        legacy.setVersion(domain.getVersion());
        
        return legacy;
    }

    private BeneficioDomain convertFromLegacyBeneficio(Beneficio legacy) {
        Money valor = Money.of(legacy.getValor());
        
        if (legacy.getId() != null) {
            return new BeneficioDomain(
                com.example.ejb.domain.valueobjects.BeneficioId.of(legacy.getId()),
                legacy.getNome(),
                legacy.getDescricao(),
                valor,
                legacy.getAtivo() != null ? legacy.getAtivo() : true
            );
        } else {
            return new BeneficioDomain(
                legacy.getNome(),
                legacy.getDescricao(),
                valor
            );
        }
    }
}


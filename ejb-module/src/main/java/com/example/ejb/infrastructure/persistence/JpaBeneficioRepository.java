package com.example.ejb.infrastructure.persistence;

import com.example.ejb.domain.entities.BeneficioDomain;
import com.example.ejb.domain.exceptions.BeneficioNotFoundException;
import com.example.ejb.domain.repositories.BeneficioRepository;
import com.example.ejb.domain.valueobjects.BeneficioId;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.TypedQuery;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class JpaBeneficioRepository implements BeneficioRepository {

    private final EntityManager entityManager;

    public JpaBeneficioRepository(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public BeneficioDomain save(BeneficioDomain beneficio) {
        BeneficioEntity entity = BeneficioMapper.toEntity(beneficio);
        entityManager.persist(entity);
        return BeneficioMapper.toDomain(entity);
    }

    @Override
    public BeneficioDomain update(BeneficioDomain beneficio) {
        BeneficioEntity entity = entityManager.find(
            BeneficioEntity.class, 
            beneficio.getId().getValue()
        );
        
        if (entity == null) {
            throw new BeneficioNotFoundException(beneficio.getId().getValue());
        }
        
        BeneficioMapper.updateEntity(entity, beneficio);
        BeneficioEntity updated = entityManager.merge(entity);
        return BeneficioMapper.toDomain(updated);
    }

    @Override
    public Optional<BeneficioDomain> findById(BeneficioId id) {
        BeneficioEntity entity = entityManager.find(
            BeneficioEntity.class, 
            id.getValue()
        );
        return Optional.ofNullable(BeneficioMapper.toDomain(entity));
    }

    @Override
    public List<BeneficioDomain> findAll() {
        TypedQuery<BeneficioEntity> query = entityManager.createQuery(
            "SELECT b FROM BeneficioEntity b ORDER BY b.nome",
            BeneficioEntity.class
        );
        
        return query.getResultList().stream()
            .map(BeneficioMapper::toDomain)
            .collect(Collectors.toList());
    }

    @Override
    public BeneficioDomain findByIdWithLock(BeneficioId id) {
        BeneficioEntity entity = entityManager.find(
            BeneficioEntity.class, 
            id.getValue(), 
            LockModeType.OPTIMISTIC
        );
        
        if (entity == null) {
            throw new BeneficioNotFoundException(id.getValue());
        }
        
        return BeneficioMapper.toDomain(entity);
    }
}


package com.example.ejb.infrastructure.persistence;

import com.example.ejb.domain.entities.BeneficioDomain;
import com.example.ejb.domain.valueobjects.BeneficioId;
import com.example.ejb.domain.valueobjects.Money;

public class BeneficioMapper {

    public static BeneficioDomain toDomain(BeneficioEntity entity) {
        if (entity == null) {
            return null;
        }

        BeneficioId id = entity.getId() != null ? BeneficioId.of(entity.getId()) : null;
        Money valor = Money.of(entity.getValor());
        
        BeneficioDomain domain = new BeneficioDomain(
            id,
            entity.getNome(),
            entity.getDescricao(),
            valor,
            entity.getAtivo() != null ? entity.getAtivo() : true
        );
        
        domain.setVersion(entity.getVersion());
        
        return domain;
    }

    public static BeneficioEntity toEntity(BeneficioDomain domain) {
        if (domain == null) {
            return null;
        }

        BeneficioEntity entity = new BeneficioEntity();
        
        if (domain.getId() != null) {
            entity.setId(domain.getId().getValue());
        }
        
        entity.setNome(domain.getNome());
        entity.setDescricao(domain.getDescricao());
        entity.setValor(domain.getValor().getValue());
        entity.setAtivo(domain.isAtivo());
        entity.setVersion(domain.getVersion());
        
        return entity;
    }

    public static void updateEntity(BeneficioEntity entity, BeneficioDomain domain) {
        if (entity == null || domain == null) {
            return;
        }

        entity.setNome(domain.getNome());
        entity.setDescricao(domain.getDescricao());
        entity.setValor(domain.getValor().getValue());
        entity.setAtivo(domain.isAtivo());
    }
}


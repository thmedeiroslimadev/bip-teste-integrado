package com.example.backend.application.mapper;

import com.example.backend.application.dto.BeneficioResponseDTO;
import com.example.backend.application.dto.CreateBeneficioRequestDTO;
import com.example.backend.domain.entities.BeneficioDomain;
import com.example.backend.domain.valueobjects.BeneficioId;
import com.example.backend.domain.valueobjects.Money;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

public class BeneficioMapper {
    
    public static BeneficioResponseDTO toResponseDTO(BeneficioDomain domain) {
        if (domain == null) {
            return null;
        }
        return new BeneficioResponseDTO(
            domain.getId() != null ? domain.getId().getValue() : null,
            domain.getNome(),
            domain.getDescricao(),
            domain.getValor().getValue(),
            domain.isAtivo(),
            domain.getVersion()
        );
    }
    
    public static List<BeneficioResponseDTO> toResponseDTOList(List<BeneficioDomain> domains) {
        if (domains == null) {
            return List.of();
        }
        return domains.stream()
            .map(BeneficioMapper::toResponseDTO)
            .collect(Collectors.toList());
    }
    
    public static BeneficioDomain toDomain(CreateBeneficioRequestDTO requestDTO) {
        if (requestDTO == null) {
            return null;
        }
        return new BeneficioDomain(
            requestDTO.getNome(),
            requestDTO.getDescricao(),
            Money.of(requestDTO.getValor())
        );
    }
    
    public static BeneficioDomain fromEjbData(Long id, String nome, String descricao, BigDecimal valor, Boolean ativo, Long version) {
        BeneficioId beneficioId = id != null ? BeneficioId.of(id) : null;
        Money money = Money.of(valor);
        return new BeneficioDomain(
            beneficioId,
            nome,
            descricao,
            money,
            ativo != null ? ativo : true,
            version
        );
    }
}


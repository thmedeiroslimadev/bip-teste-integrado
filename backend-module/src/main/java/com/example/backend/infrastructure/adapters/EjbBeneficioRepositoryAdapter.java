package com.example.backend.infrastructure.adapters;

import com.example.backend.domain.entities.BeneficioDomain;
import com.example.backend.domain.exceptions.BeneficioNotFoundException;
import com.example.backend.domain.exceptions.InsufficientBalanceException;
import com.example.backend.domain.exceptions.ServiceUnavailableException;
import com.example.backend.domain.repositories.BeneficioRepository;
import com.example.backend.infrastructure.config.EjbConnectionFactory;
import com.example.ejb.Beneficio;
import com.example.ejb.BeneficioEjbServiceRemote;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Component
public class EjbBeneficioRepositoryAdapter implements BeneficioRepository {
    
    private final EjbConnectionFactory connectionFactory;
    
    public EjbBeneficioRepositoryAdapter(EjbConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }
    
    private BeneficioEjbServiceRemote getEjbService() {
        return connectionFactory.createConnection();
    }
    
    private BeneficioDomain toDomain(Beneficio ejbEntity) {
        if (ejbEntity == null) {
            return null;
        }
        return com.example.backend.application.mapper.BeneficioMapper.fromEjbData(
            ejbEntity.getId(),
            ejbEntity.getNome(),
            ejbEntity.getDescricao(),
            ejbEntity.getValor(),
            ejbEntity.getAtivo(),
            ejbEntity.getVersion()
        );
    }
    
    private Beneficio toEjbEntity(BeneficioDomain domain) {
        if (domain == null) {
            return null;
        }
        Beneficio ejb = new Beneficio(
            domain.getNome(),
            domain.getDescricao(),
            domain.getValor().getValue()
        );
        if (domain.getId() != null) {
            ejb.setId(domain.getId().getValue());
        }
        ejb.setAtivo(domain.isAtivo());
        ejb.setVersion(domain.getVersion());
        return ejb;
    }

    @Override
    public List<BeneficioDomain> findAll() {
        log.debug("Iniciando busca de todos os benefícios via EJB");
        
        try {
            BeneficioEjbServiceRemote service = getEjbService();
            List<Beneficio> ejbList = service.findAll();
            
            log.info("Benefícios encontrados via EJB: {} registros", ejbList.size());
            
            return ejbList.stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Erro ao buscar benefícios via EJB: {}", e.getMessage(), e);
            throw new ServiceUnavailableException("Erro ao buscar benefícios: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<BeneficioDomain> findById(Long id) {
        log.debug("Buscando benefício por ID via EJB: {}", id);
        
        try {
            BeneficioEjbServiceRemote service = getEjbService();
            Beneficio ejbEntity = service.findById(id);
            
            if (ejbEntity != null) {
                log.info("Benefício encontrado via EJB: ID={}, Nome={}", id, ejbEntity.getNome());
            } else {
                log.warn("Benefício não encontrado via EJB: ID={}", id);
            }
            
            return Optional.ofNullable(toDomain(ejbEntity));
        } catch (Exception e) {
            if (e.getMessage() != null && e.getMessage().contains("não encontrado")) {
                log.warn("Benefício não encontrado via EJB: ID={}", id);
                return Optional.empty();
            }
            
            log.error("Erro ao buscar benefício ID={} via EJB: {}", id, e.getMessage(), e);
            throw new ServiceUnavailableException("Erro ao buscar benefício: " + e.getMessage(), e);
        }
    }

    @Override
    public BeneficioDomain save(BeneficioDomain beneficio) {
        log.debug("Salvando novo benefício via EJB: Nome={}", beneficio.getNome());
        
        try {
            BeneficioEjbServiceRemote service = getEjbService();
            Beneficio ejbEntity = toEjbEntity(beneficio);
            Beneficio saved = service.save(ejbEntity);
            
            log.info("Benefício salvo com sucesso via EJB: ID={}, Nome={}", 
                saved.getId(), saved.getNome());
            
            return toDomain(saved);
        } catch (Exception e) {
            log.error("Erro ao salvar benefício Nome={} via EJB: {}", 
                beneficio.getNome(), e.getMessage(), e);
            throw new ServiceUnavailableException("Erro ao salvar benefício: " + e.getMessage(), e);
        }
    }

    @Override
    public BeneficioDomain update(BeneficioDomain beneficio) {
        log.debug("Atualizando benefício via EJB: ID={}, Nome={}", 
            beneficio.getId(), beneficio.getNome());
        
        try {
            BeneficioEjbServiceRemote service = getEjbService();
            Beneficio ejbEntity = toEjbEntity(beneficio);
            Beneficio updated = service.update(ejbEntity);
            
            log.info("Benefício atualizado com sucesso via EJB: ID={}, Nome={}", 
                updated.getId(), updated.getNome());
            
            return toDomain(updated);
        } catch (Exception e) {
            log.error("Erro ao atualizar benefício ID={} via EJB: {}", 
                beneficio.getId(), e.getMessage(), e);
            throw new ServiceUnavailableException("Erro ao atualizar benefício: " + e.getMessage(), e);
        }
    }

    @Override
    public void transfer(Long fromId, Long toId, BigDecimal amount) {
        log.info("Iniciando transferência via EJB: De ID={} para ID={}, Valor={}", 
            fromId, toId, amount);
        
        try {
            BeneficioEjbServiceRemote service = getEjbService();
            service.transfer(fromId, toId, amount);
            
            log.info("Transferência realizada com sucesso via EJB: De ID={} para ID={}, Valor={}", 
                fromId, toId, amount);
                
        } catch (Exception e) {
            log.error("Erro ao realizar transferência via EJB: De ID={} para ID={}, Valor={}, Erro: {}", 
                fromId, toId, amount, e.getMessage(), e);
                
            String errorMessage = e.getMessage();
            if (errorMessage != null) {
                if (errorMessage.contains("Saldo insuficiente") || 
                    errorMessage.contains("saldo insuficiente")) {
                    throw new InsufficientBalanceException(errorMessage, e);
                }
                if (errorMessage.contains("não encontrado") || 
                    errorMessage.contains("not found")) {
                    throw new BeneficioNotFoundException(errorMessage);
                }
            }
            
            throw new ServiceUnavailableException("Erro ao realizar transferência: " + errorMessage, e);
        }
    }

    @Override
    public boolean isAvailable() {
        return connectionFactory.isServiceAvailable();
    }
}


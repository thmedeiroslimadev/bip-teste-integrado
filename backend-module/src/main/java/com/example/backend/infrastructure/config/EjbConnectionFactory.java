package com.example.backend.infrastructure.config;

import com.example.backend.domain.exceptions.ServiceUnavailableException;
import com.example.backend.infrastructure.constants.InfraConstants;
import com.example.ejb.BeneficioEjbServiceRemote;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import java.util.Properties;

@Slf4j
@Component
public class EjbConnectionFactory {
    
    @Value("${ejb.wildfly.url:" + InfraConstants.DEFAULT_WILDFLY_URL + "}")
    private String wildflyUrl;
    
    @Value("${ejb.jndi.name:" + InfraConstants.DEFAULT_JNDI_NAME + "}")
    private String jndiName;
    
    public BeneficioEjbServiceRemote createConnection() {
        log.debug("Tentando conectar ao EJB via JNDI. URL: {}, JNDI: {}", wildflyUrl, jndiName);
        
        try {
            Context context = createInitialContext();
            BeneficioEjbServiceRemote service = (BeneficioEjbServiceRemote) context.lookup(jndiName);
            
            log.info("Conexão com EJB estabelecida com sucesso. URL: {}", wildflyUrl);
            return service;
            
        } catch (NamingException e) {
            log.error("Falha ao conectar ao EJB. URL: {}, JNDI: {}, Erro: {}", 
                wildflyUrl, jndiName, e.getMessage(), e);
            
            throw new ServiceUnavailableException(InfraConstants.MSG_EJB_CONNECTION_ERROR, e);
        }
    }
    
    private Context createInitialContext() throws NamingException {
        Properties props = new Properties();
        props.put(Context.INITIAL_CONTEXT_FACTORY, InfraConstants.JNDI_INITIAL_CONTEXT_FACTORY);
        props.put(Context.PROVIDER_URL, wildflyUrl);
        return new InitialContext(props);
    }
    
    public boolean isServiceAvailable() {
        log.debug("Verificando disponibilidade do serviço EJB");
        
        try {
            createConnection();
            log.debug("Serviço EJB está disponível");
            return true;
        } catch (Exception e) {
            log.warn("Serviço EJB indisponível: {}", e.getMessage());
            return false;
        }
    }
    
    public String getWildflyUrl() {
        return wildflyUrl;
    }
    
    public String getJndiName() {
        return jndiName;
    }
}


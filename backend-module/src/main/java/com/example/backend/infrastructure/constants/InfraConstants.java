package com.example.backend.infrastructure.constants;

public final class InfraConstants {
    
    public static final String JNDI_INITIAL_CONTEXT_FACTORY = "org.wildfly.naming.client.WildFlyInitialContextFactory";
    public static final String DEFAULT_WILDFLY_URL = "http-remoting://localhost:8080";
    public static final String DEFAULT_JNDI_NAME = "ejb:/ejb-module/BeneficioEjbService!com.example.ejb.BeneficioEjbServiceRemote";
    
    public static final int DEFAULT_CONNECTION_TIMEOUT = 5000;
    public static final int MAX_RETRY_ATTEMPTS = 3;
    
    public static final String MDC_REQUEST_ID = "requestId";
    public static final String MDC_USER_ID = "userId";
    public static final String MDC_METHOD = "method";
    public static final String MDC_URI = "uri";
    
    public static final String HEADER_USER_ID = "X-User-Id";
    public static final String HEADER_REQUEST_ID = "X-Request-Id";
    
    public static final String MSG_EJB_CONNECTION_ERROR = "Não foi possível conectar ao serviço EJB. Verifique se o WildFly está rodando.";
    public static final String MSG_EJB_UNAVAILABLE_DETAILS = "Verifique se o WildFly está rodando e o EJB está deployado";
    
    public static final String PATH_ACTUATOR = "/actuator";
    public static final String PATH_HEALTH = "/health";
    
    public static final int REQUEST_ID_LENGTH = 8;
    
    private InfraConstants() {
        throw new UnsupportedOperationException("Classe de constantes não pode ser instanciada");
    }
}


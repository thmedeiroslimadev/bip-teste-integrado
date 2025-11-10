package com.example.backend.infrastructure.web;

import com.example.backend.infrastructure.constants.InfraConstants;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestLoggingFilter extends OncePerRequestFilter {
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                   HttpServletResponse response, 
                                   FilterChain filterChain) throws ServletException, IOException {
        
        long startTime = System.currentTimeMillis();
        
        String requestId = UUID.randomUUID().toString().substring(0, InfraConstants.REQUEST_ID_LENGTH);
        
        try {
            MDC.put(InfraConstants.MDC_REQUEST_ID, requestId);
            MDC.put(InfraConstants.MDC_METHOD, request.getMethod());
            MDC.put(InfraConstants.MDC_URI, request.getRequestURI());
            
            String userId = request.getHeader(InfraConstants.HEADER_USER_ID);
            if (userId != null) {
                MDC.put(InfraConstants.MDC_USER_ID, userId);
            }
            
            log.info("Requisição recebida: {} {}", request.getMethod(), request.getRequestURI());
            
            filterChain.doFilter(request, response);
            
            long duration = System.currentTimeMillis() - startTime;
            log.info("Requisição concluída: {} {} - Status: {} - Duração: {}ms", 
                request.getMethod(), request.getRequestURI(), response.getStatus(), duration);
            
        } finally {
            MDC.clear();
        }
    }
    
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path.contains(InfraConstants.PATH_ACTUATOR) || 
               path.contains(InfraConstants.PATH_HEALTH);
    }
}


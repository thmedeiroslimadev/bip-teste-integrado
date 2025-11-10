package com.example.backend.infrastructure.web;

import com.example.backend.domain.exceptions.BeneficioNotFoundException;
import com.example.backend.domain.exceptions.InsufficientBalanceException;
import com.example.backend.domain.exceptions.InvalidTransferException;
import com.example.backend.domain.exceptions.ServiceUnavailableException;
import com.example.backend.infrastructure.constants.InfraConstants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    private static final String KEY_TIMESTAMP = "timestamp";
    private static final String KEY_STATUS = "status";
    private static final String KEY_ERROR = "error";
    private static final String KEY_MESSAGE = "message";
    
    private Map<String, Object> buildErrorBody(HttpStatus status, String error, String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put(KEY_TIMESTAMP, LocalDateTime.now());
        body.put(KEY_STATUS, status.value());
        body.put(KEY_ERROR, error);
        body.put(KEY_MESSAGE, message);
        return body;
    }
    
    @ExceptionHandler(BeneficioNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleBeneficioNotFound(BeneficioNotFoundException ex) {
        log.warn("Benefício não encontrado: {}", ex.getMessage());
        
        Map<String, Object> body = buildErrorBody(
            HttpStatus.NOT_FOUND,
            "Not Found",
            ex.getMessage()
        );
        
        return new ResponseEntity<>(body, HttpStatus.NOT_FOUND);
    }
    
    @ExceptionHandler(InsufficientBalanceException.class)
    public ResponseEntity<Map<String, Object>> handleInsufficientBalance(InsufficientBalanceException ex) {
        log.warn("Saldo insuficiente (erro de negócio): {}", ex.getMessage());
        
        Map<String, Object> body = buildErrorBody(
            HttpStatus.BAD_REQUEST,
            "Insufficient Balance",
            ex.getMessage()
        );
        
        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }
    
    @ExceptionHandler(InvalidTransferException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidTransfer(InvalidTransferException ex) {
        log.warn("Transferência inválida (erro de negócio): {}", ex.getMessage());
        
        Map<String, Object> body = buildErrorBody(
            HttpStatus.BAD_REQUEST,
            "Invalid Transfer",
            ex.getMessage()
        );
        
        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }
    
    @ExceptionHandler(ServiceUnavailableException.class)
    public ResponseEntity<Map<String, Object>> handleServiceUnavailable(ServiceUnavailableException ex) {
        log.error("Serviço indisponível: {}", ex.getMessage(), ex);
        
        Map<String, Object> body = buildErrorBody(
            HttpStatus.SERVICE_UNAVAILABLE,
            "Service Unavailable",
            ex.getMessage()
        );
        body.put("details", InfraConstants.MSG_EJB_UNAVAILABLE_DETAILS);
        
        return new ResponseEntity<>(body, HttpStatus.SERVICE_UNAVAILABLE);
    }
    
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgument(IllegalArgumentException ex) {
        log.warn("Argumento inválido: {}", ex.getMessage());
        
        Map<String, Object> body = buildErrorBody(
            HttpStatus.BAD_REQUEST,
            "Bad Request",
            ex.getMessage()
        );
        
        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGenericException(Exception ex) {
        log.error("Erro inesperado: {}", ex.getMessage(), ex);
        
        Map<String, Object> body = buildErrorBody(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "Internal Server Error",
            "Erro inesperado: " + ex.getMessage()
        );
        
        return new ResponseEntity<>(body, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}


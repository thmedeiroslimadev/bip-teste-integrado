package com.example.backend.application.dto;

import java.math.BigDecimal;

public class TransferResponseDTO {
    
    private String message;
    private TransferenciaInfo transferencia;
    private BeneficioSaldoInfo origem;
    private BeneficioSaldoInfo destino;

    public TransferResponseDTO() {
    }

    public TransferResponseDTO(String message, TransferenciaInfo transferencia, 
                              BeneficioSaldoInfo origem, BeneficioSaldoInfo destino) {
        this.message = message;
        this.transferencia = transferencia;
        this.origem = origem;
        this.destino = destino;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public TransferenciaInfo getTransferencia() {
        return transferencia;
    }

    public void setTransferencia(TransferenciaInfo transferencia) {
        this.transferencia = transferencia;
    }

    public BeneficioSaldoInfo getOrigem() {
        return origem;
    }

    public void setOrigem(BeneficioSaldoInfo origem) {
        this.origem = origem;
    }

    public BeneficioSaldoInfo getDestino() {
        return destino;
    }

    public void setDestino(BeneficioSaldoInfo destino) {
        this.destino = destino;
    }

    public static class TransferenciaInfo {
        private Long fromId;
        private Long toId;
        private BigDecimal amount;

        public TransferenciaInfo() {
        }

        public TransferenciaInfo(Long fromId, Long toId, BigDecimal amount) {
            this.fromId = fromId;
            this.toId = toId;
            this.amount = amount;
        }

        public Long getFromId() {
            return fromId;
        }

        public void setFromId(Long fromId) {
            this.fromId = fromId;
        }

        public Long getToId() {
            return toId;
        }

        public void setToId(Long toId) {
            this.toId = toId;
        }

        public BigDecimal getAmount() {
            return amount;
        }

        public void setAmount(BigDecimal amount) {
            this.amount = amount;
        }
    }

    public static class BeneficioSaldoInfo {
        private Long id;
        private String nome;
        private BigDecimal saldoAntes;
        private BigDecimal saldoDepois;

        public BeneficioSaldoInfo() {
        }

        public BeneficioSaldoInfo(Long id, String nome, BigDecimal saldoAntes, BigDecimal saldoDepois) {
            this.id = id;
            this.nome = nome;
            this.saldoAntes = saldoAntes;
            this.saldoDepois = saldoDepois;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getNome() {
            return nome;
        }

        public void setNome(String nome) {
            this.nome = nome;
        }

        public BigDecimal getSaldoAntes() {
            return saldoAntes;
        }

        public void setSaldoAntes(BigDecimal saldoAntes) {
            this.saldoAntes = saldoAntes;
        }

        public BigDecimal getSaldoDepois() {
            return saldoDepois;
        }

        public void setSaldoDepois(BigDecimal saldoDepois) {
            this.saldoDepois = saldoDepois;
        }
    }
}


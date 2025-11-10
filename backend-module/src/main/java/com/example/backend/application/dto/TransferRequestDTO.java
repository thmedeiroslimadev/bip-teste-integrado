package com.example.backend.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

@Schema(description = "Dados para realizar uma transferência entre benefícios")
public class TransferRequestDTO {
    
    @Schema(description = "ID do benefício de origem (quem envia)", example = "1", required = true)
    private Long fromId;
    
    @Schema(description = "ID do benefício de destino (quem recebe)", example = "2", required = true)
    private Long toId;
    
    @Schema(description = "Valor a ser transferido", example = "100.50", required = true, minimum = "0.01")
    private BigDecimal amount;

    public TransferRequestDTO() {
    }

    public TransferRequestDTO(Long fromId, Long toId, BigDecimal amount) {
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


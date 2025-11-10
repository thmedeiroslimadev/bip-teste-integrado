package com.example.backend.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

@Schema(description = "Dados para criação de um novo benefício")
public class CreateBeneficioRequestDTO {
    
    @Schema(description = "Nome do benefício", example = "João Silva", required = true, minLength = 1, maxLength = 100)
    private String nome;
    
    @Schema(description = "Descrição detalhada do benefício", example = "Benefício alimentação", maxLength = 500)
    private String descricao;
    
    @Schema(description = "Valor inicial do benefício", example = "1000.00", required = true, minimum = "0")
    private BigDecimal valor;

    public CreateBeneficioRequestDTO() {
    }

    public CreateBeneficioRequestDTO(String nome, String descricao, BigDecimal valor) {
        this.nome = nome;
        this.descricao = descricao;
        this.valor = valor;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }
}


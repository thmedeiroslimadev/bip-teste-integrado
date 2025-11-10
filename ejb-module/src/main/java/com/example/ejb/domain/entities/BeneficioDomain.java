package com.example.ejb.domain.entities;

import com.example.ejb.domain.exceptions.InsufficientBalanceException;
import com.example.ejb.domain.exceptions.InvalidTransferException;
import com.example.ejb.domain.valueobjects.BeneficioId;
import com.example.ejb.domain.valueobjects.Money;

import java.io.Serializable;
import java.util.Objects;

public class BeneficioDomain implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final int MIN_NAME_LENGTH = 3;
    private static final int MAX_NAME_LENGTH = 100;
    private static final int MAX_DESCRIPTION_LENGTH = 255;

    private BeneficioId id;
    private String nome;
    private String descricao;
    private Money valor;
    private boolean ativo;
    private Long version;

    public BeneficioDomain(BeneficioId id, String nome, String descricao, Money valor, boolean ativo) {
        this.id = id;
        setNome(nome);
        setDescricao(descricao);
        setValor(valor);
        this.ativo = ativo;
    }

    public BeneficioDomain(String nome, String descricao, Money valor) {
        this(null, nome, descricao, valor, true);
    }

    public void debit(Money amount) {
        validateAmount(amount);
        
        if (valor.isLessThan(amount)) {
            throw new InsufficientBalanceException(valor, amount);
        }
        
        this.valor = this.valor.subtract(amount);
    }

    public void credit(Money amount) {
        validateAmount(amount);
        this.valor = this.valor.add(amount);
    }

    public void activate() {
        this.ativo = true;
    }

    public void deactivate() {
        this.ativo = false;
    }

    public void updateInfo(String nome, String descricao) {
        setNome(nome);
        setDescricao(descricao);
    }

    private void validateAmount(Money amount) {
        Objects.requireNonNull(amount, "O valor da operação é obrigatório");
        
        if (!amount.isPositive()) {
            throw new InvalidTransferException("O valor da operação deve ser maior que zero");
        }
    }

    private void setNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome do benefício é obrigatório e não pode estar vazio");
        }
        
        String trimmedNome = nome.trim();
        if (trimmedNome.length() < MIN_NAME_LENGTH) {
            throw new IllegalArgumentException(
                String.format("O nome do benefício deve ter no mínimo %d caracteres", MIN_NAME_LENGTH));
        }
        
        if (trimmedNome.length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException(
                String.format("O nome do benefício deve ter no máximo %d caracteres", MAX_NAME_LENGTH));
        }
        
        this.nome = trimmedNome;
    }

    private void setDescricao(String descricao) {
        if (descricao != null && descricao.length() > MAX_DESCRIPTION_LENGTH) {
            throw new IllegalArgumentException(
                String.format("A descrição do benefício deve ter no máximo %d caracteres", MAX_DESCRIPTION_LENGTH));
        }
        this.descricao = descricao;
    }

    private void setValor(Money valor) {
        Objects.requireNonNull(valor, "O valor do benefício é obrigatório");
        
        if (valor.isNegative()) {
            throw new IllegalArgumentException("O valor do benefício não pode ser negativo");
        }
        
        this.valor = valor;
    }

    public boolean hasId() {
        return id != null;
    }

    public boolean hasSufficientBalance(Money amount) {
        return valor.isGreaterThanOrEqual(amount);
    }

    public BeneficioId getId() {
        return id;
    }

    public void setId(BeneficioId id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public Money getValor() {
        return valor;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        BeneficioDomain that = (BeneficioDomain) obj;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("Beneficio{id=%s, nome='%s', valor=%s, ativo=%s}", 
            id, nome, valor, ativo);
    }
}


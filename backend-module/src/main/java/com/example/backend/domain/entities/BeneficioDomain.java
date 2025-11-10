package com.example.backend.domain.entities;

import com.example.backend.domain.exceptions.InsufficientBalanceException;
import com.example.backend.domain.exceptions.InvalidTransferException;
import com.example.backend.domain.valueobjects.BeneficioId;
import com.example.backend.domain.valueobjects.Money;

import java.util.Objects;

public class BeneficioDomain {
    
    private final BeneficioId id;
    private final String nome;
    private final String descricao;
    private final Money valor;
    private final boolean ativo;
    private final Long version;

    public BeneficioDomain(String nome, String descricao, Money valor) {
        this(null, nome, descricao, valor, true, null);
    }

    public BeneficioDomain(BeneficioId id, String nome, String descricao, Money valor, boolean ativo) {
        this(id, nome, descricao, valor, ativo, null);
    }

    public BeneficioDomain(BeneficioId id, String nome, String descricao, Money valor, boolean ativo, Long version) {
        validateNome(nome);
        validateDescricao(descricao);
        validateValor(valor);
        
        this.id = id;
        this.nome = nome != null ? nome.trim() : null;
        this.descricao = descricao != null ? descricao.trim() : null;
        this.valor = valor;
        this.ativo = ativo;
        this.version = version;
    }

    private void validateNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome do benefício é obrigatório e não pode estar vazio");
        }
        String trimmed = nome.trim();
        if (trimmed.length() < 3) {
            throw new IllegalArgumentException("O nome do benefício deve ter no mínimo 3 caracteres");
        }
        if (trimmed.length() > 100) {
            throw new IllegalArgumentException("O nome do benefício deve ter no máximo 100 caracteres");
        }
    }

    private void validateDescricao(String descricao) {
        if (descricao != null && descricao.trim().length() > 255) {
            throw new IllegalArgumentException("A descrição do benefício deve ter no máximo 255 caracteres");
        }
    }

    private void validateValor(Money valor) {
        Objects.requireNonNull(valor, "O valor do benefício é obrigatório");
        if (valor.isNegative()) {
            throw new IllegalArgumentException("O valor do benefício não pode ser negativo");
        }
    }

    public void debit(Money amount) {
        Objects.requireNonNull(amount, "O valor a ser debitado é obrigatório");
        
        if (!amount.isPositive()) {
            throw new InvalidTransferException("O valor a ser debitado deve ser maior que zero");
        }
        
        if (!hasSufficientBalance(amount)) {
            java.text.NumberFormat formatter = java.text.NumberFormat.getCurrencyInstance(new java.util.Locale("pt", "BR"));
            throw new InsufficientBalanceException(
                "Saldo insuficiente para realizar a operação. Saldo disponível: " + formatter.format(valor.getValue()) + ", Valor solicitado: " + formatter.format(amount.getValue())
            );
        }
        
        Money novoValor = valor.subtract(amount);
        updateValor(novoValor);
    }

    public void credit(Money amount) {
        Objects.requireNonNull(amount, "O valor a ser creditado é obrigatório");
        
        if (!amount.isPositive()) {
            throw new InvalidTransferException("O valor a ser creditado deve ser maior que zero");
        }
        
        Money novoValor = valor.add(amount);
        updateValor(novoValor);
    }

    private void updateValor(Money novoValor) {
    }

    public boolean hasSufficientBalance(Money amount) {
        return valor.isGreaterThanOrEqual(amount);
    }

    public BeneficioDomain activate() {
        return new BeneficioDomain(id, nome, descricao, valor, true, version);
    }

    public BeneficioDomain deactivate() {
        return new BeneficioDomain(id, nome, descricao, valor, false, version);
    }

    public void updateInfo(String novoNome, String novaDescricao) {
        validateNome(novoNome);
        validateDescricao(novaDescricao);
    }

    public boolean hasId() {
        return id != null;
    }

    public BeneficioId getId() {
        return id;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BeneficioDomain that = (BeneficioDomain) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "BeneficioDomain{" +
                "id=" + (id != null ? id.getValue() : "null") +
                ", nome='" + nome + '\'' +
                ", valor=" + valor +
                ", ativo=" + ativo +
                '}';
    }
}



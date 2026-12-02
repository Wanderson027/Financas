package com.wanderson.financas.gasto.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "gasto")
public class Gasto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valor;

    @Column(nullable = false, length = 255)
    private String descricao;

    @Column(name = "registrado_em", nullable = false)
    private LocalDateTime registradoEm;

    protected Gasto() {
    }

    public Gasto(BigDecimal valor, String descricao, LocalDateTime registradoEm) {
        this.valor = valor;
        this.descricao = descricao;
        this.registradoEm = registradoEm;
    }

    public Long getId() {
        return id;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public String getDescricao() {
        return descricao;
    }

    public LocalDateTime getRegistradoEm() {
        return registradoEm;
    }
}

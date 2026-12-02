package com.wanderson.financas.relatorio.dto;

import java.math.BigDecimal;

public record ItemPorDescricao(String descricao, BigDecimal total, long quantidade) {
}

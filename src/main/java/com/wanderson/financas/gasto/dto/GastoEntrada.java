package com.wanderson.financas.gasto.dto;

import java.math.BigDecimal;

public record GastoEntrada(BigDecimal valor, String descricao) {
}

package com.wanderson.financas.relatorio.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record DiaGastos(LocalDate dia, BigDecimal total, List<ItemGasto> itens) {
}

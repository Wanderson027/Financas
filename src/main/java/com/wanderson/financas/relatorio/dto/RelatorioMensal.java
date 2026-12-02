package com.wanderson.financas.relatorio.dto;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

public record RelatorioMensal(
        YearMonth mes,
        BigDecimal total,
        long quantidade,
        List<ItemPorDescricao> porDescricao,
        List<DiaGastos> porDia,
        YearMonth mesAnterior,
        YearMonth mesProximo
) {
}

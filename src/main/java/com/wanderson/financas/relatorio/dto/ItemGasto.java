package com.wanderson.financas.relatorio.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ItemGasto(Long id, BigDecimal valor, String descricao, LocalDateTime registradoEm) {
}

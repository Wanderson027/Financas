package com.wanderson.financas.gasto;

import com.wanderson.financas.gasto.dto.GastoEntrada;
import com.wanderson.financas.gasto.service.GastoEntradaInvalidaException;
import com.wanderson.financas.gasto.service.GastoEntradaParser;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GastoEntradaParserTest {

    private final GastoEntradaParser parser = new GastoEntradaParser();

    @Test
    void parseFormatoBrasileiro() {
        GastoEntrada entrada = parser.parse("45,90 mercado");
        assertEquals(new BigDecimal("45.90"), entrada.valor());
        assertEquals("mercado", entrada.descricao());
    }

    @Test
    void parseFormatoPonto() {
        GastoEntrada entrada = parser.parse("12.5 uber");
        assertEquals(new BigDecimal("12.50"), entrada.valor());
        assertEquals("uber", entrada.descricao());
    }

    @Test
    void parseQueryShortcut() {
        GastoEntrada entrada = parser.parseQuery("45.90", "mercado");
        assertEquals(new BigDecimal("45.90"), entrada.valor());
        assertEquals("mercado", entrada.descricao());
    }

    @Test
    void rejeitaEntradaInvalida() {
        assertThrows(GastoEntradaInvalidaException.class, () -> parser.parse("mercado"));
        assertThrows(GastoEntradaInvalidaException.class, () -> parser.parse("0 cafe"));
        assertThrows(GastoEntradaInvalidaException.class, () -> parser.parse(""));
    }
}

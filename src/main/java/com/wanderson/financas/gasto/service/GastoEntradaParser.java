package com.wanderson.financas.gasto.service;

import com.wanderson.financas.gasto.dto.GastoEntrada;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class GastoEntradaParser {

    private static final Pattern PADRAO = Pattern.compile(
            "^\\s*(\\d{1,3}(?:\\.\\d{3})*,\\d{1,2}|\\d+(?:[.,]\\d{1,2})?)\\s+(.+?)\\s*$"
    );

    public GastoEntrada parse(String entrada) {
        if (!StringUtils.hasText(entrada)) {
            throw new GastoEntradaInvalidaException("Informe o gasto, por exemplo: 45,90 mercado");
        }

        Matcher matcher = PADRAO.matcher(entrada.trim());
        if (!matcher.matches()) {
            throw new GastoEntradaInvalidaException(
                    "Formato inválido. Use valor e descrição, ex.: 45,90 mercado"
            );
        }

        BigDecimal valor = parseValor(matcher.group(1));
        String descricao = matcher.group(2).trim();

        if (valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new GastoEntradaInvalidaException("O valor deve ser maior que zero");
        }
        if (!StringUtils.hasText(descricao)) {
            throw new GastoEntradaInvalidaException("Informe a descrição do gasto");
        }
        if (descricao.length() > 255) {
            throw new GastoEntradaInvalidaException("A descrição deve ter no máximo 255 caracteres");
        }

        return new GastoEntrada(valor, descricao);
    }

    public GastoEntrada parseQuery(String valorRaw, String descricao) {
        if (!StringUtils.hasText(valorRaw) || !StringUtils.hasText(descricao)) {
            throw new GastoEntradaInvalidaException("Use ?v=45.90&d=mercado");
        }
        return parse(valorRaw.trim() + " " + descricao.trim());
    }

    private BigDecimal parseValor(String raw) {
        String normalizado = raw.trim();
        try {
            if (normalizado.contains(",") && normalizado.contains(".")) {
                normalizado = normalizado.replace(".", "").replace(",", ".");
            } else if (normalizado.contains(",")) {
                normalizado = normalizado.replace(",", ".");
            }
            return new BigDecimal(normalizado).setScale(2, RoundingMode.HALF_UP);
        } catch (NumberFormatException ex) {
            throw new GastoEntradaInvalidaException("Valor inválido: " + raw);
        }
    }
}

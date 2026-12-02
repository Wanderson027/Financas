package com.wanderson.financas.config;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

@Component("dinheiro")
public class DinheiroFormatter {

    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");

    public String format(BigDecimal valor) {
        if (valor == null) {
            return NumberFormat.getCurrencyInstance(PT_BR).format(BigDecimal.ZERO);
        }
        return NumberFormat.getCurrencyInstance(PT_BR).format(valor);
    }
}

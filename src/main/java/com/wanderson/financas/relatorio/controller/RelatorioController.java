package com.wanderson.financas.relatorio.controller;

import com.wanderson.financas.relatorio.dto.RelatorioMensal;
import com.wanderson.financas.relatorio.service.MesInvalidoException;
import com.wanderson.financas.relatorio.service.RelatorioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Controller
public class RelatorioController {

    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");
    private static final DateTimeFormatter MES_LABEL =
            DateTimeFormatter.ofPattern("MMMM 'de' yyyy", PT_BR);

    private final RelatorioService relatorioService;

    public RelatorioController(RelatorioService relatorioService) {
        this.relatorioService = relatorioService;
    }

    @GetMapping("/mes")
    public String mesAtual(Model model) {
        return render(relatorioService.montarMesAtual(), model);
    }

    @GetMapping("/mes/{anoMes}")
    public String mes(@PathVariable("anoMes") String anoMes, Model model) {
        try {
            YearMonth mes = relatorioService.parseMes(anoMes);
            return render(relatorioService.montar(mes), model);
        } catch (MesInvalidoException ex) {
            model.addAttribute("erro", ex.getMessage());
            return render(relatorioService.montarMesAtual(), model);
        }
    }

    private String render(RelatorioMensal relatorio, Model model) {
        model.addAttribute("relatorio", relatorio);
        model.addAttribute("mesLabel", capitalizar(relatorio.mes().format(MES_LABEL)));
        model.addAttribute("totalFormatado", formatar(relatorio.total()));
        model.addAttribute("mesAnteriorPath", "/mes/" + relatorio.mesAnterior());
        model.addAttribute("mesProximoPath", "/mes/" + relatorio.mesProximo());
        return "mes";
    }

    private String formatar(BigDecimal valor) {
        return NumberFormat.getCurrencyInstance(PT_BR).format(valor);
    }

    private String capitalizar(String texto) {
        if (texto == null || texto.isBlank()) {
            return texto;
        }
        return Character.toUpperCase(texto.charAt(0)) + texto.substring(1);
    }
}

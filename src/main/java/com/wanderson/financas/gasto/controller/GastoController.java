package com.wanderson.financas.gasto.controller;

import com.wanderson.financas.gasto.dto.RegistroGastoForm;
import com.wanderson.financas.gasto.entity.Gasto;
import com.wanderson.financas.gasto.service.GastoEntradaInvalidaException;
import com.wanderson.financas.gasto.service.GastoService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

@Controller
public class GastoController {

    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");

    private final GastoService gastoService;

    public GastoController(GastoService gastoService) {
        this.gastoService = gastoService;
    }

    @GetMapping("/")
    public String inicio(
            @RequestParam(value = "v", required = false) String valor,
            @RequestParam(value = "d", required = false) String descricao,
            @ModelAttribute("form") RegistroGastoForm form,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (StringUtils.hasText(valor) || StringUtils.hasText(descricao)) {
            try {
                Gasto gasto = gastoService.registrarPorQuery(valor, descricao);
                redirectAttributes.addFlashAttribute("sucesso", mensagemSucesso(gasto));
                return "redirect:/";
            } catch (GastoEntradaInvalidaException ex) {
                model.addAttribute("erro", ex.getMessage());
            }
        }
        return "index";
    }

    @PostMapping("/")
    public String registrar(
            @Valid @ModelAttribute("form") RegistroGastoForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("erro", bindingResult.getAllErrors().get(0).getDefaultMessage());
            return "index";
        }

        try {
            Gasto gasto = gastoService.registrar(form.getEntrada());
            redirectAttributes.addFlashAttribute("sucesso", mensagemSucesso(gasto));
            return "redirect:/";
        } catch (GastoEntradaInvalidaException ex) {
            model.addAttribute("erro", ex.getMessage());
            return "index";
        }
    }

    private String mensagemSucesso(Gasto gasto) {
        return "Registrado: " + formatarValor(gasto.getValor()) + " — " + gasto.getDescricao();
    }

    private String formatarValor(BigDecimal valor) {
        return NumberFormat.getCurrencyInstance(PT_BR).format(valor);
    }
}

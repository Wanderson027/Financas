package com.wanderson.financas.gasto.dto;

import jakarta.validation.constraints.NotBlank;

public class RegistroGastoForm {

    @NotBlank(message = "Informe o gasto, por exemplo: 45,90 mercado")
    private String entrada;

    public String getEntrada() {
        return entrada;
    }

    public void setEntrada(String entrada) {
        this.entrada = entrada;
    }
}

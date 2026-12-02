package com.wanderson.financas.gasto.service;

import com.wanderson.financas.gasto.dto.GastoEntrada;
import com.wanderson.financas.gasto.entity.Gasto;
import com.wanderson.financas.gasto.repository.GastoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;

@Service
public class GastoService {

    private final GastoRepository gastoRepository;
    private final GastoEntradaParser parser;
    private final Clock clock;

    public GastoService(GastoRepository gastoRepository, GastoEntradaParser parser, Clock clock) {
        this.gastoRepository = gastoRepository;
        this.parser = parser;
        this.clock = clock;
    }

    @Transactional
    public Gasto registrar(String entrada) {
        GastoEntrada dados = parser.parse(entrada);
        return salvar(dados);
    }

    @Transactional
    public Gasto registrarPorQuery(String valor, String descricao) {
        GastoEntrada dados = parser.parseQuery(valor, descricao);
        return salvar(dados);
    }

    private Gasto salvar(GastoEntrada dados) {
        LocalDateTime agora = LocalDateTime.now(clock);
        Gasto gasto = new Gasto(dados.valor(), dados.descricao(), agora);
        return gastoRepository.save(gasto);
    }
}

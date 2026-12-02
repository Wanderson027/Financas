package com.wanderson.financas.relatorio.service;

import com.wanderson.financas.gasto.entity.Gasto;
import com.wanderson.financas.gasto.repository.GastoRepository;
import com.wanderson.financas.relatorio.dto.DiaGastos;
import com.wanderson.financas.relatorio.dto.ItemGasto;
import com.wanderson.financas.relatorio.dto.ItemPorDescricao;
import com.wanderson.financas.relatorio.dto.RelatorioMensal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class RelatorioService {

    private final GastoRepository gastoRepository;
    private final Clock clock;

    public RelatorioService(GastoRepository gastoRepository, Clock clock) {
        this.gastoRepository = gastoRepository;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public RelatorioMensal montarMesAtual() {
        return montar(YearMonth.now(clock));
    }

    @Transactional(readOnly = true)
    public RelatorioMensal montar(YearMonth mes) {
        LocalDateTime inicio = mes.atDay(1).atStartOfDay();
        LocalDateTime fim = mes.plusMonths(1).atDay(1).atStartOfDay();

        List<Gasto> gastos = gastoRepository
                .findByRegistradoEmGreaterThanEqualAndRegistradoEmLessThanOrderByRegistradoEmDesc(inicio, fim);

        BigDecimal total = gastos.stream()
                .map(Gasto::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<ItemPorDescricao> porDescricao = agregarPorDescricao(gastos);
        List<DiaGastos> porDia = agruparPorDia(gastos);

        return new RelatorioMensal(
                mes,
                total,
                gastos.size(),
                porDescricao,
                porDia,
                mes.minusMonths(1),
                mes.plusMonths(1)
        );
    }

    public YearMonth parseMes(String yyyyMm) {
        try {
            return YearMonth.parse(yyyyMm);
        } catch (Exception ex) {
            throw new MesInvalidoException("Mês inválido. Use o formato yyyy-MM, ex.: 2026-03");
        }
    }

    private List<ItemPorDescricao> agregarPorDescricao(List<Gasto> gastos) {
        Map<String, List<Gasto>> agrupado = gastos.stream()
                .collect(Collectors.groupingBy(
                        gasto -> gasto.getDescricao().toLowerCase(Locale.ROOT),
                        LinkedHashMap::new,
                        Collectors.toList()
                ));

        return agrupado.values().stream()
                .map(lista -> {
                    Gasto primeiro = lista.get(0);
                    BigDecimal soma = lista.stream()
                            .map(Gasto::getValor)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    return new ItemPorDescricao(primeiro.getDescricao(), soma, lista.size());
                })
                .sorted(Comparator.comparing(ItemPorDescricao::total).reversed())
                .toList();
    }

    private List<DiaGastos> agruparPorDia(List<Gasto> gastos) {
        Map<LocalDate, List<Gasto>> porData = new LinkedHashMap<>();
        for (Gasto gasto : gastos) {
            LocalDate dia = gasto.getRegistradoEm().toLocalDate();
            porData.computeIfAbsent(dia, key -> new ArrayList<>()).add(gasto);
        }

        return porData.entrySet().stream()
                .sorted(Map.Entry.<LocalDate, List<Gasto>>comparingByKey().reversed())
                .map(entry -> {
                    List<ItemGasto> itens = entry.getValue().stream()
                            .map(g -> new ItemGasto(g.getId(), g.getValor(), g.getDescricao(), g.getRegistradoEm()))
                            .toList();
                    BigDecimal totalDia = itens.stream()
                            .map(ItemGasto::valor)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    return new DiaGastos(entry.getKey(), totalDia, itens);
                })
                .toList();
    }
}

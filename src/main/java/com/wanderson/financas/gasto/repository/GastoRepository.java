package com.wanderson.financas.gasto.repository;

import com.wanderson.financas.gasto.entity.Gasto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface GastoRepository extends JpaRepository<Gasto, Long> {

    List<Gasto> findByRegistradoEmGreaterThanEqualAndRegistradoEmLessThanOrderByRegistradoEmDesc(
            LocalDateTime inicio,
            LocalDateTime fim
    );
}

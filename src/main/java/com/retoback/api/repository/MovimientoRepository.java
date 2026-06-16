package com.retoback.api.repository;

import com.retoback.api.entity.Movimiento;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {
    List<Movimiento> findByEliminadoFalse();
    Optional<Movimiento> findByMovimientoIdAndEliminadoFalse(Long movimientoId);
    List<Movimiento> findByCuentaCuentaIdAndEliminadoFalse(Long cuentaId);
    List<Movimiento> findByCuentaCuentaIdInAndEliminadoFalseAndFechaBetween(List<Long> cuentaIds, LocalDateTime desde, LocalDateTime hasta);
    List<Movimiento> findByCuentaCuentaIdAndEliminadoFalseAndFechaBetween(Long cuentaId, LocalDateTime desde, LocalDateTime hasta);
}

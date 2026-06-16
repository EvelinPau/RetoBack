package com.retoback.api.repository;

import com.retoback.api.entity.Cuenta;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CuentaRepository extends JpaRepository<Cuenta, Long> {
    List<Cuenta> findByEstadoTrue();
    Optional<Cuenta> findByCuentaIdAndEstadoTrue(Long cuentaId);
    List<Cuenta> findByClientePersonaIdAndEstadoTrue(Long clienteId);
    boolean existsByNumeroCuenta(String numeroCuenta);
}



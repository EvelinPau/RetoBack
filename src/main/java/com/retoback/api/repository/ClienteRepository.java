package com.retoback.api.repository;

import com.retoback.api.entity.Cliente;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    List<Cliente> findByEstadoTrue();
    boolean existsByIdentificacion(String identificacion);
}


package com.retoback.api.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class ResilienceService {

    /**
     * Método de demostración para Circuit Breaker
     */
    public String operacionConCircuito(String id) {
        log.info("Ejecutando operación con Circuit Breaker para ID: {}", id);
        return "Operación exitosa para: " + id;
    }

    /**
     * Método de demostración para Retry
     */
    public String operacionConReintento(String id) {
        log.info("Intentando operación con Retry para ID: {}", id);
        return "Operación completada para: " + id;
    }

    /**
     * Método de demostración para Time Limiter
     */
    public String operacionConTimeout(String id) {
        log.info("Ejecutando operación con Timeout para ID: {}", id);
        try {
            Thread.sleep(100);
            return "Operación completada en tiempo para: " + id;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "Operación interrumpida: " + id;
        }
    }

    /**
     * Método de demostración combinada
     */
    public String operacionCombinada(String id) {
        log.info("Ejecutando operación combinada (Retry + Circuit Breaker) para ID: {}", id);
        return "Operación combinada exitosa para: " + id;
    }

    /**
     * Método para simular una falla
     */
    public String operacionQueSimulaFalla(String id, boolean debeFallar) {
        log.info("Ejecutando operación que simula falla para ID: {}", id);
        if (debeFallar) {
            log.error("Simulando falla para ID: {}", id);
            throw new RuntimeException("Falla simulada para demostración");
        }
        return "Operación exitosa para: " + id;
    }
}


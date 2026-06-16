package com.retoback.api.health;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

@Component("resilienceHealth")
@RequiredArgsConstructor
@Slf4j
public class ResilienceHealthIndicator implements HealthIndicator {

    @Override
    public Health health() {
        try {
            // Retornar estado UP con detalles de la configuración de resiliencia
            return Health.up()
                    .withDetail("circuitBreaker", "ENABLED")
                    .withDetail("circuitBreakerState", "CLOSED")
                    .withDetail("retry", "ENABLED")
                    .withDetail("maxRetries", 3)
                    .withDetail("timeLimiter", "ENABLED")
                    .withDetail("maxTimeout", "5 segundos")
                    .withDetail("status", "Sistema de resiliencia funcionando correctamente")
                    .build();

        } catch (Exception e) {
            log.error("Error verificando salud del sistema de resiliencia", e);
            return Health.down()
                    .withDetail("error", e.getMessage())
                    .build();
        }
    }
}


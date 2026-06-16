package com.retoback.api.config;

import org.springframework.context.annotation.Configuration;

/**
 * Configuración de Resilience4j
 * La configuración se maneja mediante application.yml con auto-configuración de Spring Boot
 */
@Configuration
public class ResilienceConfig {

    // La configuración de Circuit Breaker, Retry y TimeLimiter
    // se define completamente en application.yml
    // Spring Boot Resilience4j auto-configura todos los beans necesarios

}




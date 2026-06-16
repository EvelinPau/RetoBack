package com.retoback.api.controller;

import com.retoback.api.service.ResilienceService;
import com.retoback.api.util.LoggingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/resilience")
@RequiredArgsConstructor
@Slf4j
public class ResilienceController {

    private final ResilienceService resilienceService;
    private final LoggingService loggingService;

    /**
     * Endpoint para probar Circuit Breaker
     * GET /api/resilience/circuit-breaker?id=123
     */
    @GetMapping("/circuit-breaker")
    public Map<String, Object> testCircuitBreaker(@RequestParam String id) {
        long startTime = System.currentTimeMillis();
        log.info("Prueba de Circuit Breaker solicitada para ID: {}", id);
        Map<String, Object> response = new HashMap<>();
        try {
            String result = resilienceService.operacionConCircuito(id);
            response.put("status", "success");
            response.put("message", result);
            response.put("pattern", "Circuit Breaker");
            
            Map<String, Object> details = new HashMap<>();
            details.put("patternType", "CIRCUIT_BREAKER");
            details.put("testId", id);
            details.put("durationMs", System.currentTimeMillis() - startTime);
            
            loggingService.logResilienceEvent("CIRCUIT_BREAKER", "SUCCESS", "Prueba de circuit breaker completada", details);
        } catch (Exception e) {
            log.error("Error en Circuit Breaker: {}", e.getMessage());
            response.put("status", "failure");
            response.put("message", e.getMessage());
            response.put("pattern", "Circuit Breaker");
            
            Map<String, Object> details = new HashMap<>();
            details.put("patternType", "CIRCUIT_BREAKER");
            details.put("testId", id);
            details.put("durationMs", System.currentTimeMillis() - startTime);
            
            loggingService.logResilienceEvent("CIRCUIT_BREAKER", "FAILURE", "Fallo en prueba de circuit breaker", details);
        }
        return response;
    }

    @GetMapping("/retry")
    public Map<String, Object> testRetry(@RequestParam String id) {
        long startTime = System.currentTimeMillis();
        log.info("Prueba de Retry solicitada para ID: {}", id);
        Map<String, Object> response = new HashMap<>();
        try {
            String result = resilienceService.operacionConReintento(id);
            response.put("status", "success");
            response.put("message", result);
            response.put("pattern", "Retry");
            response.put("maxAttempts", 3);
            
            Map<String, Object> details = new HashMap<>();
            details.put("patternType", "RETRY");
            details.put("testId", id);
            details.put("maxAttempts", 3);
            details.put("durationMs", System.currentTimeMillis() - startTime);
            
            loggingService.logResilienceEvent("RETRY", "SUCCESS", "Prueba de retry completada", details);
        } catch (Exception e) {
            log.error("Error en Retry: {}", e.getMessage());
            response.put("status", "failure");
            response.put("message", e.getMessage());
            response.put("pattern", "Retry");
            
            Map<String, Object> details = new HashMap<>();
            details.put("patternType", "RETRY");
            details.put("testId", id);
            details.put("maxAttempts", 3);
            details.put("durationMs", System.currentTimeMillis() - startTime);
            
            loggingService.logResilienceEvent("RETRY", "FAILURE", "Fallo en prueba de retry", details);
        }
        return response;
    }

    @GetMapping("/timeout")
    public Map<String, Object> testTimeout(@RequestParam String id) {
        long startTime = System.currentTimeMillis();
        log.info("Prueba de Timeout solicitada para ID: {}", id);
        Map<String, Object> response = new HashMap<>();
        try {
            String result = resilienceService.operacionConTimeout(id);
            response.put("status", "success");
            response.put("message", result);
            response.put("pattern", "Time Limiter");
            response.put("maxDuration", "5 segundos");
            
            Map<String, Object> details = new HashMap<>();
            details.put("patternType", "TIME_LIMITER");
            details.put("testId", id);
            details.put("maxTimeoutMs", 5000);
            details.put("durationMs", System.currentTimeMillis() - startTime);
            
            loggingService.logResilienceEvent("TIME_LIMITER", "SUCCESS", "Prueba de timeout completada", details);
            return response;
        } catch (Exception e) {
            log.error("Error en Timeout: {}", e.getMessage());
            response.put("status", "failure");
            response.put("message", e.getMessage());
            response.put("pattern", "Time Limiter");
            
            Map<String, Object> details = new HashMap<>();
            details.put("patternType", "TIME_LIMITER");
            details.put("testId", id);
            details.put("maxTimeoutMs", 5000);
            details.put("durationMs", System.currentTimeMillis() - startTime);
            
            loggingService.logResilienceEvent("TIME_LIMITER", "FAILURE", "Fallo en prueba de timeout", details);
            return response;
        }
    }

    @GetMapping("/combined")
    public Map<String, Object> testCombined(@RequestParam String id) {
        long startTime = System.currentTimeMillis();
        log.info("Prueba combinada (Retry + Circuit Breaker) solicitada para ID: {}", id);
        Map<String, Object> response = new HashMap<>();
        try {
            String result = resilienceService.operacionCombinada(id);
            response.put("status", "success");
            response.put("message", result);
            response.put("patterns", "Retry + Circuit Breaker");
            response.put("maxRetries", 3);
            response.put("circuitBreakerThreshold", "5 fallos");
            
            Map<String, Object> details = new HashMap<>();
            details.put("patternType", "COMBINED");
            details.put("patterns", "RETRY + CIRCUIT_BREAKER");
            details.put("testId", id);
            details.put("maxRetries", 3);
            details.put("durationMs", System.currentTimeMillis() - startTime);
            
            loggingService.logResilienceEvent("COMBINED", "SUCCESS", "Prueba combinada completada", details);
        } catch (Exception e) {
            log.error("Error en operación combinada: {}", e.getMessage());
            response.put("status", "failure");
            response.put("message", e.getMessage());
            response.put("patterns", "Retry + Circuit Breaker");
            
            Map<String, Object> details = new HashMap<>();
            details.put("patternType", "COMBINED");
            details.put("patterns", "RETRY + CIRCUIT_BREAKER");
            details.put("testId", id);
            details.put("maxRetries", 3);
            details.put("durationMs", System.currentTimeMillis() - startTime);
            
            loggingService.logResilienceEvent("COMBINED", "FAILURE", "Fallo en prueba combinada", details);
        }
        return response;
    }

    @GetMapping("/simulate-failure")
    public Map<String, Object> simulateFailure(@RequestParam String id, @RequestParam boolean shouldFail) {
        long startTime = System.currentTimeMillis();
        log.info("Simulación de falla solicitada para ID: {} (shouldFail: {})", id, shouldFail);
        Map<String, Object> response = new HashMap<>();
        try {
            String result = resilienceService.operacionQueSimulaFalla(id, shouldFail);
            response.put("status", "success");
            response.put("message", result);
            response.put("simulatedFailure", shouldFail);
            
            Map<String, Object> details = new HashMap<>();
            details.put("testId", id);
            details.put("simulated", shouldFail);
            details.put("durationMs", System.currentTimeMillis() - startTime);
            
            loggingService.logResilienceEvent("SIMULATION", "SUCCESS", "Simulación de falla manejada correctamente", details);
        } catch (Exception e) {
            log.warn("Falla simulada capturada: {}", e.getMessage());
            response.put("status", "failure");
            response.put("message", resilienceService.operacionConCircuito(id));
            response.put("simulatedFailure", shouldFail);
            response.put("fallbackActivated", true);
            
            Map<String, Object> details = new HashMap<>();
            details.put("testId", id);
            details.put("simulated", shouldFail);
            details.put("fallbackActivated", true);
            details.put("durationMs", System.currentTimeMillis() - startTime);
            
            loggingService.logResilienceEvent("SIMULATION", "FAILURE", "Simulación de falla capturada y manejada", details);
        }
        return response;
    }

    @GetMapping("/patterns")
    public Map<String, Object> getResiliencePatterns() {
        Map<String, Object> patterns = new HashMap<>();
        
        Map<String, String> circuitBreaker = new HashMap<>();
        circuitBreaker.put("description", "Abre cuando hay fallo repetido, rechaza llamadas");
        circuitBreaker.put("timeout", "30 segundos en estado abierto");
        circuitBreaker.put("failureThreshold", "50%");
        patterns.put("circuitBreaker", circuitBreaker);

        Map<String, String> retry = new HashMap<>();
        retry.put("description", "Reintenta automáticamente con espera exponencial");
        retry.put("maxAttempts", "3 intentos");
        retry.put("initialWait", "1 segundo");
        retry.put("backoffMultiplier", "2x");
        patterns.put("retry", retry);

        Map<String, String> timeLimiter = new HashMap<>();
        timeLimiter.put("description", "Cancela si la operación excede el tiempo");
        timeLimiter.put("maxDuration", "5 segundos");
        timeLimiter.put("canCancel", "true");
        patterns.put("timeLimiter", timeLimiter);

        return patterns;
    }
}

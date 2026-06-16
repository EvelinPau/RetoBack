package com.retoback.api.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Servicio para registrar eventos con contexto enriquecido en formato JSON
 * Utiliza LogEventBuilder para construir eventos de forma fluida
 */
@Component
@Slf4j
public class LoggingService {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Registra evento de operación exitosa
     */
    public void logOperationSuccess(String operation, String entityType, Object entityId, Map<String, Object> details) {
        var logEvent = new LogEventBuilder("OPERATION_SUCCESS")
                .operation(operation)
                .entityType(entityType)
                .entityId(entityId)
                .details(details)
                .build();
        log.info("{}", convertToJson(logEvent));
    }

    /**
     * Registra fallo de operación
     */
    public void logOperationFailure(String operation, String entityType, Object entityId, Exception exception, Map<String, Object> details) {
        var logEvent = new LogEventBuilder("OPERATION_FAILURE")
                .operation(operation)
                .entityType(entityType)
                .entityId(entityId)
                .details(details)
                .exception(exception)
                .build();
        log.error("{}", convertToJson(logEvent));
    }

    /**
     * Registra validación fallida
     */
    public void logValidationFailure(String entityType, String field, String errorMessage, Object attemptedValue) {
        var logEvent = new LogEventBuilder("VALIDATION_FAILURE")
                .operation("validate")
                .entityType(entityType)
                .detail("field", field)
                .detail("errorMessage", errorMessage)
                .detail("attemptedValue", attemptedValue)
                .build();
        log.warn("{}", convertToJson(logEvent));
    }

    /**
     * Registra evento de seguridad
     */
    public void logSecurityEvent(String eventType, String details, Object relatedEntity) {
        var logEvent = new LogEventBuilder(eventType)
                .detail("eventCategory", "SECURITY")
                .detail("details", details)
                .detail("relatedEntity", relatedEntity)
                .build();
        log.warn("{}", convertToJson(logEvent));
    }

    /**
     * Registra evento de rendimiento (para operaciones lentas)
     */
    public void logPerformanceWarning(String operation, String entityType, long durationMs, Map<String, Object> details) {
        var logEvent = new LogEventBuilder("PERFORMANCE_WARNING")
                .operation(operation)
                .entityType(entityType)
                .detail("durationMs", durationMs)
                .details(details)
                .build();

        if (durationMs > 5000) {
            log.warn("{}", convertToJson(logEvent));
        } else {
            log.info("{}", convertToJson(logEvent));
        }
    }

    /**
     * Registra evento de resilencia (reintentos, circuit breaker, etc)
     */
    public void logResilienceEvent(String patternType, String status, String description, Map<String, Object> details) {
        var logEvent = new LogEventBuilder("RESILIENCE_EVENT")
                .pattern(patternType)
                .status(status)
                .description(description)
                .details(details)
                .build();

        if ("FAILURE".equals(status) || "OPEN".equals(status)) {
            log.warn("{}", convertToJson(logEvent));
        } else {
            log.info("{}", convertToJson(logEvent));
        }
    }

    /**
     * Registra evento de acceso a datos
     */
    public void logDataAccess(String operation, String entityType, int recordCount, Map<String, Object> filters) {
        var logEvent = new LogEventBuilder("DATA_ACCESS")
                .operation(operation)
                .entityType(entityType)
                .detail("recordCount", recordCount)
                .details(filters)
                .build();

        log.info("{}", convertToJson(logEvent));
    }

    /**
     * Convierte objeto a JSON string
     */
    private String convertToJson(Map<String, Object> logEvent) {
        try {
            return objectMapper.writeValueAsString(logEvent);
        } catch (Exception e) {
            // Fallback si falla la conversión a JSON
            return logEvent.toString();
        }
    }
}



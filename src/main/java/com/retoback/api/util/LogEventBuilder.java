package com.retoback.api.util;

import java.util.HashMap;
import java.util.Map;

/**
 * Builder para construir eventos de log de forma fluida y clara.
 * Reduce boilerplate code en LoggingService y controladores.
 */
public class LogEventBuilder {
    private final Map<String, Object> event = new HashMap<>();

    public LogEventBuilder(String eventType) {
        this.event.put("timestamp", System.currentTimeMillis());
        this.event.put("eventType", eventType);
    }

    public LogEventBuilder operation(String operation) {
        this.event.put("operation", operation);
        return this;
    }

    public LogEventBuilder entityType(String entityType) {
        this.event.put("entityType", entityType);
        return this;
    }

    public LogEventBuilder entityId(Object entityId) {
        if (entityId != null) {
            this.event.put("entityId", entityId);
        }
        return this;
    }

    public LogEventBuilder detail(String key, Object value) {
        if (value != null) {
            Map<String, Object> details = (Map<String, Object>) this.event.computeIfAbsent("details", k -> new HashMap<>());
            details.put(key, value);
        }
        return this;
    }

    public LogEventBuilder details(Map<String, Object> details) {
        if (details != null && !details.isEmpty()) {
            this.event.put("details", details);
        }
        return this;
    }

    public LogEventBuilder exception(Exception ex) {
        if (ex != null) {
            Map<String, Object> exceptionInfo = new HashMap<>();
            exceptionInfo.put("type", ex.getClass().getSimpleName());
            exceptionInfo.put("message", ex.getMessage());
            this.event.put("exception", exceptionInfo);
        }
        return this;
    }

    public LogEventBuilder status(String status) {
        this.event.put("status", status);
        return this;
    }

    public LogEventBuilder pattern(String pattern) {
        this.event.put("pattern", pattern);
        return this;
    }

    public LogEventBuilder description(String description) {
        this.event.put("description", description);
        return this;
    }

    public Map<String, Object> build() {
        return new HashMap<>(event);
    }
}


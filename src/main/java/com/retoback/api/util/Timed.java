package com.retoback.api.util;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Anotación para registrar automáticamente el tiempo de ejecución de métodos.
 * Elimina la necesidad de código manual de timing en servicios.
 *
 * Uso:
 * @Timed(operation = "CREATE", entityType = "Cliente")
 * public ClienteResponse create(ClienteRequest request) { ... }
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Timed {
    String operation() default "";
    String entityType() default "";
    boolean logDuration() default true;
}


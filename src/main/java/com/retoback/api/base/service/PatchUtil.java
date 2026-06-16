package com.retoback.api.base.service;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Utilidad para manejar operaciones de PATCH (actualización parcial).
 * Reduce el código boilerplate en servicios que implementan actualización parcial.
 */
public class PatchUtil {

    private PatchUtil() {
        // Clase utilitaria
    }

    /**
     * Aplica un cambio a una entidad si el nuevo valor no es nulo.
     *
     * @param <T> Tipo del valor
     * @param <E> Tipo de la entidad
     * @param newValue Nuevo valor (puede ser nulo)
     * @param setter Función para establecer el valor en la entidad
     */
    public static <T, E> void patchField(T newValue, Consumer<T> setter) {
        if (newValue != null) {
            setter.accept(newValue);
        }
    }

    /**
     * Aplica un cambio a una entidad si el nuevo valor no es nulo y pasa la validación.
     *
     * @param <T> Tipo del valor
     * @param <E> Tipo de la entidad
     * @param newValue Nuevo valor (puede ser nulo)
     * @param validator Predicado que valida el nuevo valor
     * @param setter Función para establecer el valor en la entidad
     * @param errorMessage Mensaje de error si la validación falla
     * @throws IllegalArgumentException si la validación falla
     */
    public static <T, E> void patchFieldWithValidation(
            T newValue,
            java.util.function.Predicate<T> validator,
            Consumer<T> setter,
            String errorMessage) {
        if (newValue != null) {
            if (!validator.test(newValue)) {
                throw new IllegalArgumentException(errorMessage);
            }
            setter.accept(newValue);
        }
    }
}


package com.retoback.api.base.service;

import com.retoback.api.exception.BusinessException;
import java.util.function.Predicate;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Utilidad para validaciones comunes en servicios.
 * Proporciona métodos genéricos para validar unicidad de campos.
 */
public class ValidationUtil {

    private ValidationUtil() {
        // Clase utilitaria
    }

    /**
     * Valida que un campo sea único en la base de datos.
     *
     * @param <T> Tipo de entidad
     * @param value Valor del campo a validar
     * @param existsPredicate Predicado que verifica si el campo existe
     * @param errorMessage Mensaje de error si el campo no es único
     * @throws BusinessException si el campo ya existe
     */
    public static <T> void validateUnique(
            T value,
            Predicate<T> existsPredicate,
            String errorMessage) {
        if (existsPredicate.test(value)) {
            throw new BusinessException(errorMessage);
        }
    }

    /**
     * Valida que un campo sea único, permitiendo el mismo valor para la entidad actual.
     *
     * @param <T> Tipo entidad
     * @param <V> Tipo de valor
     * @param currentValue Valor actual de la entidad
     * @param newValue Nuevo valor propuesto
     * @param existsPredicate Predicado que verifica si el campo existe
     * @param errorMessage Mensaje de error si el campo no es único
     * @throws BusinessException si el nuevo valor ya existe en otra entidad
     */
    public static <T, V> void validateUniqueIfChanged(
            V currentValue,
            V newValue,
            Predicate<V> existsPredicate,
            String errorMessage) {
        if (!currentValue.equals(newValue) && existsPredicate.test(newValue)) {
            throw new BusinessException(errorMessage);
        }
    }
}


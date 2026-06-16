package com.retoback.api.service;

import com.retoback.api.exception.NotFoundException;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

/**
 * Clase base abstracta que proporciona operaciones CRUD genéricas.
 * Reduce la duplicación de código en los servicios específicos.
 * Optimizado para performance: solo transacciones en lectura donde es necesario.
 *
 * @param <T>  Tipo de entidad
 * @param <ID> Tipo de ID de la entidad
 * @param <R>  Tipo de respuesta DTO
 */
public abstract class AbstractCrudService<T, ID, R> {

    protected final JpaRepository<T, ID> repository;

    public AbstractCrudService(JpaRepository<T, ID> repository) {
        this.repository = repository;
    }

    /**
     * Obtiene entidad por ID con validación de estado activo
     * Optimizado: una sola operación de lectura
     */
    public T getEntity(ID id) {
        return repository.findById(id)
                .filter(this::isActive)
                .orElseThrow(() -> new NotFoundException(getNotFoundMessage()));
    }

    /**
     * Obtiene DTO por ID (lectura sin transacción innecesaria)
     */
    public R getById(ID id) {
        return toResponse(getEntity(id));
    }

    /**
     * Obtiene todas las entidades activas como DTOs
     * Optimizado: un stream sin transacción explícita para lecturas
     */
    public List<R> getAll() {
        return getActiveList().stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Método abstracto que debe ser implementado por subclases.
     * Define la lógica de filtrado de entidades activas.
     * Optimización: subclases deben usar queries directamente si es posible.
     */
    protected abstract List<T> getActiveList();

    /**
     * Método abstracto que debe ser implementado por subclases.
     * Define si una entidad está activa.
     */
    protected abstract boolean isActive(T entity);

    /**
     * Método abstracto que debe ser implementado por subclases.
     * Convierte de entidad a DTO de respuesta.
     */
    protected abstract R toResponse(T entity);

    /**
     * Mensaje de error cuando la entidad no es encontrada.
     */
    protected abstract String getNotFoundMessage();
}



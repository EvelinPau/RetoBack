package com.retoback.api.base.service;

import com.retoback.api.exception.NotFoundException;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

/**
 * Clase base abstracta mejorada que proporciona operaciones CRUD genéricas.
 * Reduce la duplicación de código en los servicios específicos.
 *
 * @param <T>  Tipo de entidad
 * @param <ID> Tipo de ID de la entidad
 * @param <R>  Tipo de respuesta DTO
 */
public abstract class BaseService<T, ID, R> {

    protected final JpaRepository<T, ID> repository;

    public BaseService(JpaRepository<T, ID> repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<R> getAll() {
        return getActiveList().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public R getById(ID id) {
        return toResponse(getEntity(id));
    }

    @Transactional(readOnly = true)
    public T getEntity(ID id) {
        return repository.findById(id)
                .filter(this::isActive)
                .orElseThrow(() -> new NotFoundException(getNotFoundMessage()));
    }

    /**
     * Recupera la lista de entidades activas.
     * Debe ser implementado por subclases.
     */
    protected abstract List<T> getActiveList();

    /**
     * Determina si una entidad está activa.
     * Debe ser implementado por subclases.
     */
    protected abstract boolean isActive(T entity);

    /**
     * Convierte de entidad a DTO de respuesta.
     * Debe ser implementado por subclases.
     */
    protected abstract R toResponse(T entity);

    /**
     * Mensaje de error cuando la entidad no es encontrada.
     * Debe ser implementado por subclases.
     */
    protected abstract String getNotFoundMessage();
}


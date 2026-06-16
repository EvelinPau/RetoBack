package com.retoback.api.base.mapper;

import org.mapstruct.MappingTarget;

/**
 * Interfaz base para mappers que manejan conversiones entre entidades y DTOs.
 *
 * @param <E> Tipo de entidad
 * @param <RQ> Tipo de request DTO
 * @param <RS> Tipo de response DTO
 */
public interface BaseMapper<E, RQ, RS> {

    /**
     * Convierte una entidad a un DTO de respuesta.
     */
    RS toResponse(E entity);

    /**
     * Convierte un DTO de solicitud a una entidad.
     */
    E toEntity(RQ request);

    /**
     * Actualiza una entidad existente con datos de un DTO de solicitud.
     */
    void updateEntity(RQ request, @MappingTarget E entity);
}


package com.retoback.api.base.entity;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;

/**
 * Clase base para entidades que soportan soft delete mediante un campo estado/activo.
 * Extiende BaseEntity con funcionalidad de desactivación lógica.
 */
@MappedSuperclass
@Getter
@Setter
public abstract class SoftDeleteableEntity extends BaseEntity {

    @Column(nullable = false)
    private Boolean estado = true;

    public boolean isActive() {
        return estado != null && estado;
    }
}


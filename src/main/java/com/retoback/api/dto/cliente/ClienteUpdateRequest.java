package com.retoback.api.dto.cliente;

import com.retoback.api.entity.Genero;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ClienteUpdateRequest(
        String nombre,
        Genero genero,
        @Min(0) Integer edad,
        String identificacion,
        String direccion,
        String telefono,
        String contrasena,
        Boolean estado
) {
}


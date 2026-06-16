package com.retoback.api.dto.cliente;

import com.retoback.api.entity.Genero;

public record ClienteResponse(
        Long clienteId,
        String nombre,
        Genero genero,
        Integer edad,
        String identificacion,
        String direccion,
        String telefono,
        Boolean estado
) {
}


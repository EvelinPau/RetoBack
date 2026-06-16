package com.retoback.api.dto.cliente;

public record ClientePatchRequest(
        String nombre,
        String direccion,
        String telefono,
        Boolean estado,
        String contrasena
) {
}


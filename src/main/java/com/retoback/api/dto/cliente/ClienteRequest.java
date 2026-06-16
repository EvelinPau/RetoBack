package com.retoback.api.dto.cliente;

import com.retoback.api.entity.Genero;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ClienteRequest(
        @NotBlank String nombre,
        @NotNull Genero genero,
        @NotNull @Min(0) Integer edad,
        @NotBlank String identificacion,
        @NotBlank String direccion,
        @NotBlank String telefono,
        @NotBlank String contrasena,
        Boolean estado
) {
}


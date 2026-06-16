package com.retoback.api.dto.cuenta;

import com.retoback.api.entity.TipoCuenta;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record CuentaRequest(
        @NotBlank String numeroCuenta,
        @NotNull TipoCuenta tipoCuenta,
        @NotNull @DecimalMin("0.00") BigDecimal saldoInicial,
        Boolean estado,
        @NotNull Long clienteId
) {
}


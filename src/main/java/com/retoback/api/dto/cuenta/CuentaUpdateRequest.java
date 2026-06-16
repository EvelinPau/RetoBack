package com.retoback.api.dto.cuenta;

import com.retoback.api.entity.TipoCuenta;
import jakarta.validation.constraints.DecimalMin;
import java.math.BigDecimal;

public record CuentaUpdateRequest(
        String numeroCuenta,
        TipoCuenta tipoCuenta,
        @DecimalMin("0.00") BigDecimal saldoInicial,
        Boolean estado,
        Long clienteId
) {
}


package com.retoback.api.dto.cuenta;

import com.retoback.api.entity.TipoCuenta;

public record CuentaPatchRequest(
        TipoCuenta tipoCuenta,
        Boolean estado
) {
}


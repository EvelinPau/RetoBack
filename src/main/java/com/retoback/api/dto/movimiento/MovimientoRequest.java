package com.retoback.api.dto.movimiento;

import com.retoback.api.entity.TipoMovimiento;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record MovimientoRequest(
        @NotNull TipoMovimiento tipoMovimiento,
        @NotNull @DecimalMin("0.01") BigDecimal valor,
        @NotNull Long cuentaId
) {
}


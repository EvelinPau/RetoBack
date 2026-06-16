package com.retoback.api.dto.reporte;

import com.retoback.api.entity.TipoMovimiento;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ReporteMovimientoItem(
        LocalDateTime fecha,
        TipoMovimiento tipoMovimiento,
        BigDecimal valor,
        BigDecimal saldo
) {
}


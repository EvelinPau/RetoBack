package com.retoback.api.dto.reporte;

import com.retoback.api.entity.TipoCuenta;
import java.math.BigDecimal;
import java.util.List;

public record ReporteCuentaItem(
        Long cuentaId,
        String numeroCuenta,
        TipoCuenta tipoCuenta,
        BigDecimal saldoDisponible,
        List<ReporteMovimientoItem> movimientos
) {
}


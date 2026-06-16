package com.retoback.api.dto.reporte;

import java.time.LocalDate;
import java.util.List;
import java.math.BigDecimal;

public record ReporteEstadoCuentaResponse(
        Long clienteId,
        String nombreCliente,
        LocalDate desde,
        LocalDate hasta,
        List<ReporteCuentaItem> cuentas,
        BigDecimal totalDebitos,
        BigDecimal totalCreditos,
        String pdfBase64
) {
}

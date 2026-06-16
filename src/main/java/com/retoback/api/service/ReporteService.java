package com.retoback.api.service;

import com.retoback.api.dto.reporte.ReporteCuentaItem;
import com.retoback.api.dto.reporte.ReporteEstadoCuentaItemResponse;
import com.retoback.api.dto.reporte.ReporteEstadoCuentaResponse;
import com.retoback.api.dto.reporte.ReporteMovimientoItem;
import com.retoback.api.entity.Cliente;
import com.retoback.api.entity.Cuenta;
import com.retoback.api.entity.Movimiento;
import com.retoback.api.entity.TipoCuenta;
import com.retoback.api.entity.TipoMovimiento;
import com.retoback.api.exception.BusinessException;
import com.retoback.api.repository.CuentaRepository;
import com.retoback.api.repository.MovimientoRepository;
import com.retoback.api.util.AppConstants;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.properties.UnitValue;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReporteService {

    private static final DateTimeFormatter FORMATO_FECHA_REPORTE = DateTimeFormatter.ofPattern(AppConstants.DATE_FORMAT_REPORT);

    private final ClienteService clienteService;
    private final CuentaRepository cuentaRepository;
    private final MovimientoRepository movimientoRepository;

    public ReporteService(ClienteService clienteService, CuentaRepository cuentaRepository, MovimientoRepository movimientoRepository) {
        this.clienteService = clienteService;
        this.cuentaRepository = cuentaRepository;
        this.movimientoRepository = movimientoRepository;
    }

    @Transactional(readOnly = true)
    public List<ReporteEstadoCuentaItemResponse> generarEstadoCuenta(Long clienteId, LocalDate desde, LocalDate hasta) {
        validarRangoFechas(desde, hasta);
        clienteService.getEntity(clienteId);
        
        List<Cuenta> cuentas = cuentaRepository.findByClientePersonaIdAndEstadoTrue(clienteId);
        if (cuentas.isEmpty()) {
            return List.of();
        }

        Map<Long, Cuenta> cuentasPorId = cuentas.stream()
                .collect(Collectors.toMap(Cuenta::getCuentaId, Function.identity()));
        List<Long> cuentaIds = cuentas.stream()
                .map(Cuenta::getCuentaId)
                .toList();

        LocalDateTime fechaDesde = desde.atStartOfDay();
        LocalDateTime fechaHasta = hasta.atTime(LocalTime.MAX);

        List<Movimiento> movimientos = movimientoRepository
                .findByCuentaCuentaIdInAndEliminadoFalseAndFechaBetween(cuentaIds, fechaDesde, fechaHasta);

        return movimientos.stream()
                .sorted((a, b) -> b.getFecha().compareTo(a.getFecha()))
                .map(movimiento -> toItemResponse(movimiento, cuentasPorId.get(movimiento.getCuenta().getCuentaId())))
                .toList();
    }

    private ReporteEstadoCuentaItemResponse toItemResponse(Movimiento movimiento, Cuenta cuenta) {
        return new ReporteEstadoCuentaItemResponse(
                movimiento.getFecha().format(FORMATO_FECHA_REPORTE),
                cuenta.getCliente().getNombre(),
                cuenta.getNumeroCuenta(),
                obtenerDescripcionTipoCuenta(cuenta.getTipoCuenta()),
                cuenta.getSaldoInicial(),
                cuenta.getEstado(),
                movimiento.getValor(),
                movimiento.getSaldo()
        );
    }

    private String obtenerDescripcionTipoCuenta(TipoCuenta tipoCuenta) {
        return tipoCuenta == TipoCuenta.CORRIENTE ? AppConstants.ACCOUNT_TYPE_CHECKING : AppConstants.ACCOUNT_TYPE_SAVINGS;
    }

    private void validarRangoFechas(LocalDate desde, LocalDate hasta) {
        if (desde.isAfter(hasta)) {
            throw new BusinessException(AppConstants.INVALID_DATE_RANGE);
        }
    }

    @Transactional(readOnly = true)
    public ReporteEstadoCuentaResponse generarReporteCompleto(Long clienteId, LocalDate desde, LocalDate hasta) {
        validarRangoFechas(desde, hasta);
        Cliente cliente = (Cliente) clienteService.getEntity(clienteId);

        List<Cuenta> cuentas = cuentaRepository.findByClientePersonaIdAndEstadoTrue(clienteId);
        LocalDateTime fechaDesde = desde.atStartOfDay();
        LocalDateTime fechaHasta = hasta.atTime(LocalTime.MAX);

        BigDecimal globalDebitos = BigDecimal.ZERO;
        BigDecimal globalCreditos = BigDecimal.ZERO;

        List<ReporteCuentaItem> cuentasDto = new java.util.ArrayList<>();

        for (Cuenta cuenta : cuentas) {
            List<Movimiento> movimientos = movimientoRepository
                    .findByCuentaCuentaIdAndEliminadoFalseAndFechaBetween(cuenta.getCuentaId(), fechaDesde, fechaHasta);

            List<ReporteMovimientoItem> movimientosDto = movimientos.stream()
                    .map(m -> new ReporteMovimientoItem(m.getFecha(), m.getTipoMovimiento(), m.getValor(), m.getSaldo()))
                    .toList();

            BigDecimal debitosCuenta = movimientos.stream()
                    .filter(m -> m.getTipoMovimiento() == TipoMovimiento.RETIRO)
                    .map(m -> m.getValor().abs())
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal creditosCuenta = movimientos.stream()
                    .filter(m -> m.getTipoMovimiento() == TipoMovimiento.DEPOSITO)
                    .map(m -> m.getValor())
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            globalDebitos = globalDebitos.add(debitosCuenta);
            globalCreditos = globalCreditos.add(creditosCuenta);

            cuentasDto.add(new ReporteCuentaItem(
                    cuenta.getCuentaId(),
                    cuenta.getNumeroCuenta(),
                    cuenta.getTipoCuenta(),
                    cuenta.getSaldoDisponible(),
                    movimientosDto
            ));
        }

        String pdfBase64 = generarPdfBase64(cliente, desde, hasta, cuentasDto, globalDebitos, globalCreditos);

        return new ReporteEstadoCuentaResponse(
                clienteId,
                cliente.getNombre(),
                desde,
                hasta,
                cuentasDto,
                globalDebitos,
                globalCreditos,
                pdfBase64
        );
    }

    private String generarPdfBase64(Cliente cliente, LocalDate desde, LocalDate hasta, List<ReporteCuentaItem> cuentas, BigDecimal totalDebitos, BigDecimal totalCreditos) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            PdfWriter writer = new PdfWriter(baos);
            PdfDocument pdf = new PdfDocument(writer);
            Document document = new Document(pdf);

            document.add(new Paragraph("Estado de Cuenta").setFontSize(20).setBold());
            document.add(new Paragraph("Cliente: " + cliente.getNombre()));
            document.add(new Paragraph("Periodo: " + desde + " - " + hasta));
            document.add(new Paragraph("\n"));

            for (ReporteCuentaItem cuenta : cuentas) {
                document.add(new Paragraph("Cuenta: " + cuenta.numeroCuenta() + " (" + cuenta.tipoCuenta() + ")"));
                document.add(new Paragraph("Saldo Disponible: " + cuenta.saldoDisponible()));

                Table table = new Table(UnitValue.createPointArray(new float[]{100f, 100f, 100f, 100f}));
                table.addHeaderCell("Fecha");
                table.addHeaderCell("Tipo");
                table.addHeaderCell("Valor");
                table.addHeaderCell("Saldo");

                for (ReporteMovimientoItem mov : cuenta.movimientos()) {
                    table.addCell(mov.fecha().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
                    table.addCell(mov.tipoMovimiento().toString());
                    table.addCell(mov.valor().toString());
                    table.addCell(mov.saldo().toString());
                }
                document.add(table);
                document.add(new Paragraph("\n"));
            }

            document.add(new Paragraph("RESUMEN GLOBAL").setBold());
            document.add(new Paragraph("Total Débitos: " + totalDebitos));
            document.add(new Paragraph("Total Créditos: " + totalCreditos));

            document.close();
            return Base64.getEncoder().encodeToString(baos.toByteArray());
        } catch (Exception e) {
            throw new BusinessException("Error al generar el PDF: " + e.getMessage());
        }
    }
}

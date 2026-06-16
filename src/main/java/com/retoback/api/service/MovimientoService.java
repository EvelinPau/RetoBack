package com.retoback.api.service;

import com.retoback.api.dto.mapper.MovimientoMapper;
import com.retoback.api.dto.movimiento.MovimientoPatchRequest;
import com.retoback.api.dto.movimiento.MovimientoRequest;
import com.retoback.api.dto.movimiento.MovimientoResponse;
import com.retoback.api.entity.Cuenta;
import com.retoback.api.entity.Movimiento;
import com.retoback.api.entity.TipoMovimiento;
import com.retoback.api.exception.BusinessException;
import com.retoback.api.exception.NotFoundException;
import com.retoback.api.repository.CuentaRepository;
import com.retoback.api.repository.MovimientoRepository;
import com.retoback.api.util.AppConstants;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MovimientoService {

    private final MovimientoRepository movimientoRepository;
    private final CuentaService cuentaService;
    private final CuentaRepository cuentaRepository;
    private final MovimientoMapper movimientoMapper;

    public MovimientoService(
            MovimientoRepository movimientoRepository,
            CuentaService cuentaService,
            CuentaRepository cuentaRepository,
            MovimientoMapper movimientoMapper) {
        this.movimientoRepository = movimientoRepository;
        this.cuentaService = cuentaService;
        this.cuentaRepository = cuentaRepository;
        this.movimientoMapper = movimientoMapper;
    }

    @Transactional(readOnly = true)
    public List<MovimientoResponse> getAll() {
        return movimientoRepository.findByEliminadoFalse().stream()
                .map(movimientoMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public MovimientoResponse getById(Long movimientoId) {
        return movimientoMapper.toResponse(getEntity(movimientoId));
    }

    @Transactional
    public MovimientoResponse create(MovimientoRequest request) {
        Cuenta cuenta = cuentaService.getEntity(request.cuentaId());
        BigDecimal saldoActual = cuenta.getSaldoDisponible();
        BigDecimal valorOperacion = request.valor();

        if (request.tipoMovimiento() == TipoMovimiento.RETIRO) {
            validarSaldoDisponible(saldoActual, valorOperacion);
            cuenta.setSaldoDisponible(saldoActual.subtract(valorOperacion));
            valorOperacion = valorOperacion.negate();
        } else {
            cuenta.setSaldoDisponible(saldoActual.add(valorOperacion));
        }

        Movimiento movimiento = new Movimiento();
        movimiento.setCuenta(cuenta);
        movimiento.setFecha(LocalDateTime.now());
        movimiento.setTipoMovimiento(request.tipoMovimiento());
        movimiento.setValor(valorOperacion);
        movimiento.setSaldo(cuenta.getSaldoDisponible());

        cuentaRepository.save(cuenta);
        return movimientoMapper.toResponse(movimientoRepository.save(movimiento));
    }

    @Transactional
    public MovimientoResponse update(Long movimientoId, MovimientoRequest request) {
        throw new BusinessException(AppConstants.MOVEMENT_MODIFICATION_NOT_ALLOWED);
    }

    @Transactional
    public MovimientoResponse patch(Long movimientoId, MovimientoPatchRequest request) {
        Movimiento movimiento = getEntity(movimientoId);
        if (request.eliminado() != null) {
            movimiento.setEliminado(request.eliminado());
        }
        return movimientoMapper.toResponse(movimientoRepository.save(movimiento));
    }

    @Transactional
    public void delete(Long movimientoId) {
        Movimiento movimiento = getEntity(movimientoId);
        movimiento.setEliminado(true);
        movimientoRepository.save(movimiento);
    }

    @Transactional(readOnly = true)
    public Movimiento getEntity(Long movimientoId) {
        return movimientoRepository.findByMovimientoIdAndEliminadoFalse(movimientoId)
                .orElseThrow(() -> new NotFoundException(AppConstants.MOVEMENT_NOT_FOUND));
    }

    private void validarSaldoDisponible(BigDecimal saldoActual, BigDecimal valorOperacion) {
        if (saldoActual.compareTo(valorOperacion) < 0) {
            throw new BusinessException(AppConstants.INSUFFICIENT_BALANCE);
        }
    }
}


package com.retoback.api.service;

import com.retoback.api.dto.cuenta.CuentaPatchRequest;
import com.retoback.api.dto.cuenta.CuentaRequest;
import com.retoback.api.dto.cuenta.CuentaResponse;
import com.retoback.api.dto.cuenta.CuentaUpdateRequest;
import com.retoback.api.dto.mapper.CuentaMapper;
import com.retoback.api.entity.Cliente;
import com.retoback.api.entity.Cuenta;
import com.retoback.api.exception.BusinessException;
import com.retoback.api.repository.CuentaRepository;
import com.retoback.api.util.AppConstants;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CuentaService extends AbstractCrudService<Cuenta, Long, CuentaResponse> {

    private final CuentaRepository cuentaRepository;
    private final ClienteService clienteService;
    private final CuentaMapper cuentaMapper;

    public CuentaService(CuentaRepository cuentaRepository, ClienteService clienteService, CuentaMapper cuentaMapper) {
        super(cuentaRepository);
        this.cuentaRepository = cuentaRepository;
        this.clienteService = clienteService;
        this.cuentaMapper = cuentaMapper;
    }

    @Transactional
    public CuentaResponse create(CuentaRequest request) {
        validarNumeroCuentaUnico(request.numeroCuenta());
        Cliente cliente = clienteService.getEntity(request.clienteId());
        Cuenta cuenta = cuentaMapper.toEntity(request);
        cuenta.setCliente(cliente);
        return cuentaMapper.toResponse(cuentaRepository.save(cuenta));
    }

    @Transactional
    public CuentaResponse update(Long cuentaId, CuentaUpdateRequest request) {
        Cuenta cuenta = getEntity(cuentaId);
        if (request.numeroCuenta() != null && !cuenta.getNumeroCuenta().equals(request.numeroCuenta())) {
            validarNumeroCuentaUnico(request.numeroCuenta());
        }
        if (request.clienteId() != null) {
            Cliente cliente = clienteService.getEntity(request.clienteId());
            cuenta.setCliente(cliente);
        }
        cuentaMapper.updateEntity(request, cuenta);
        return cuentaMapper.toResponse(cuentaRepository.save(cuenta));
    }

    @Transactional
    public CuentaResponse patch(Long cuentaId, CuentaPatchRequest request) {
        Cuenta cuenta = getEntity(cuentaId);
        if (request.tipoCuenta() != null) {
            cuenta.setTipoCuenta(request.tipoCuenta());
        }
        if (request.estado() != null) {
            cuenta.setEstado(request.estado());
        }
        return cuentaMapper.toResponse(cuentaRepository.save(cuenta));
    }

    @Transactional
    public void delete(Long cuentaId) {
        Cuenta cuenta = getEntity(cuentaId);
        cuenta.setEstado(false);
        cuentaRepository.save(cuenta);
    }

    @Override
    protected List<Cuenta> getActiveList() {
        return cuentaRepository.findByEstadoTrue();
    }

    @Override
    protected boolean isActive(Cuenta entity) {
        return entity.getEstado();
    }

    @Override
    protected CuentaResponse toResponse(Cuenta entity) {
        return cuentaMapper.toResponse(entity);
    }

    @Override
    protected String getNotFoundMessage() {
        return AppConstants.ACCOUNT_NOT_FOUND;
    }

    private void validarNumeroCuentaUnico(String numeroCuenta) {
        if (cuentaRepository.existsByNumeroCuenta(numeroCuenta)) {
            throw new BusinessException(AppConstants.ACCOUNT_NUMBER_ALREADY_EXISTS);
        }
    }
}



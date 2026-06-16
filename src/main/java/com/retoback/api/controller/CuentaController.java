package com.retoback.api.controller;

import com.retoback.api.dto.cuenta.CuentaPatchRequest;
import com.retoback.api.dto.cuenta.CuentaRequest;
import com.retoback.api.dto.cuenta.CuentaResponse;
import com.retoback.api.dto.cuenta.CuentaUpdateRequest;
import com.retoback.api.service.CuentaService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/cuentas")
public class CuentaController extends AbstractCrudController<CuentaRequest, CuentaResponse, CuentaPatchRequest, CuentaUpdateRequest> {

    private final CuentaService cuentaService;

    public CuentaController(CuentaService cuentaService) {
        this.cuentaService = cuentaService;
    }

    @Override
    protected java.util.List<CuentaResponse> getAll() {
        return cuentaService.getAll();
    }

    @Override
    protected CuentaResponse getById(Long id) {
        return cuentaService.getById(id);
    }

    @Override
    protected CuentaResponse create(CuentaRequest request) {
        return cuentaService.create(request);
    }

    @Override
    protected CuentaResponse update(Long id, CuentaUpdateRequest request) {
        return cuentaService.update(id, request);
    }

    @Override
    protected CuentaResponse patch(Long id, CuentaPatchRequest request) {
        return cuentaService.patch(id, request);
    }

    @Override
    protected void delete(Long id) {
        cuentaService.delete(id);
    }
}


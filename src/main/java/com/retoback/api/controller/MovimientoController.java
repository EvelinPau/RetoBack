package com.retoback.api.controller;

import com.retoback.api.dto.movimiento.MovimientoPatchRequest;
import com.retoback.api.dto.movimiento.MovimientoRequest;
import com.retoback.api.dto.movimiento.MovimientoResponse;
import com.retoback.api.service.MovimientoService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/movimientos")
public class MovimientoController extends AbstractCrudController<MovimientoRequest, MovimientoResponse, MovimientoPatchRequest, MovimientoRequest> {

    private final MovimientoService movimientoService;

    public MovimientoController(MovimientoService movimientoService) {
        this.movimientoService = movimientoService;
    }

    @Override
    protected java.util.List<MovimientoResponse> getAll() {
        return movimientoService.getAll();
    }

    @Override
    protected MovimientoResponse getById(Long id) {
        return movimientoService.getById(id);
    }

    @Override
    protected MovimientoResponse create(MovimientoRequest request) {
        return movimientoService.create(request);
    }

    @Override
    protected MovimientoResponse update(Long id, MovimientoRequest request) {
        return movimientoService.update(id, request);
    }

    @Override
    protected MovimientoResponse patch(Long id, MovimientoPatchRequest request) {
        return movimientoService.patch(id, request);
    }

    @Override
    protected void delete(Long id) {
        movimientoService.delete(id);
    }
}


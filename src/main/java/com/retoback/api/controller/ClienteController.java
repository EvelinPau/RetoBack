package com.retoback.api.controller;

import com.retoback.api.dto.cliente.ClientePatchRequest;
import com.retoback.api.dto.cliente.ClienteRequest;
import com.retoback.api.dto.cliente.ClienteResponse;
import com.retoback.api.dto.cliente.ClienteUpdateRequest;
import com.retoback.api.service.ClienteService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/clientes")
public class ClienteController extends AbstractCrudController<ClienteRequest, ClienteResponse, ClientePatchRequest, ClienteUpdateRequest> {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @Override
    protected java.util.List<ClienteResponse> getAll() {
        return clienteService.getAll();
    }

    @Override
    protected ClienteResponse getById(Long id) {
        return clienteService.getById(id);
    }

    @Override
    protected ClienteResponse create(ClienteRequest request) {
        return clienteService.create(request);
    }

    @Override
    protected ClienteResponse update(Long id, ClienteUpdateRequest request) {
        return clienteService.update(id, request);
    }

    @Override
    protected ClienteResponse patch(Long id, ClientePatchRequest request) {
        return clienteService.patch(id, request);
    }

    @Override
    protected void delete(Long id) {
        clienteService.delete(id);
    }
}


package com.retoback.api.service;

import com.retoback.api.dto.cliente.ClientePatchRequest;
import com.retoback.api.dto.cliente.ClienteRequest;
import com.retoback.api.dto.cliente.ClienteResponse;
import com.retoback.api.dto.cliente.ClienteUpdateRequest;
import com.retoback.api.dto.mapper.ClienteMapper;
import com.retoback.api.entity.Cliente;
import com.retoback.api.exception.BusinessException;
import com.retoback.api.repository.ClienteRepository;
import com.retoback.api.util.AppConstants;
import com.retoback.api.util.PasswordEncoderService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClienteService extends AbstractCrudService<Cliente, Long, ClienteResponse> {

    private final ClienteRepository clienteRepository;
    private final ClienteMapper clienteMapper;
    private final PasswordEncoderService passwordEncoderService;

    public ClienteService(ClienteRepository clienteRepository, ClienteMapper clienteMapper, PasswordEncoderService passwordEncoderService) {
        super(clienteRepository);
        this.clienteRepository = clienteRepository;
        this.clienteMapper = clienteMapper;
        this.passwordEncoderService = passwordEncoderService;
    }

    @Transactional
    public ClienteResponse create(ClienteRequest request) {
        validarIdentificacionUnica(request.identificacion());
        Cliente cliente = clienteMapper.toEntity(request);
        // Encriptar contraseña
        if (cliente.getContrasena() != null) {
            cliente.setContrasena(passwordEncoderService.encode(cliente.getContrasena()));
        }
        return clienteMapper.toResponse(clienteRepository.save(cliente));
    }

    @Transactional
    public ClienteResponse update(Long clienteId, ClienteUpdateRequest request) {
        Cliente cliente = getEntity(clienteId);
        if (request.identificacion() != null && !cliente.getIdentificacion().equals(request.identificacion())) {
            validarIdentificacionUnica(request.identificacion());
        }
        clienteMapper.updateEntity(request, cliente);
        // Encriptar contraseña si se proporciona
        if (request.contrasena() != null) {
            cliente.setContrasena(passwordEncoderService.encode(request.contrasena()));
        }
        return clienteMapper.toResponse(clienteRepository.save(cliente));
    }

    @Transactional
    public ClienteResponse patch(Long clienteId, ClientePatchRequest request) {
        Cliente cliente = getEntity(clienteId);
        if (request.nombre() != null) {
            cliente.setNombre(request.nombre());
        }
        if (request.direccion() != null) {
            cliente.setDireccion(request.direccion());
        }
        if (request.telefono() != null) {
            cliente.setTelefono(request.telefono());
        }
        if (request.estado() != null) {
            cliente.setEstado(request.estado());
        }
        if (request.contrasena() != null) {
            cliente.setContrasena(passwordEncoderService.encode(request.contrasena()));
        }
        return clienteMapper.toResponse(clienteRepository.save(cliente));
    }

    @Transactional
    public void delete(Long clienteId) {
        Cliente cliente = getEntity(clienteId);
        cliente.setEstado(false);
        clienteRepository.save(cliente);
    }

    @Override
    protected List<Cliente> getActiveList() {
        return clienteRepository.findByEstadoTrue();
    }

    @Override
    protected boolean isActive(Cliente entity) {
        return entity.getEstado();
    }

    @Override
    protected ClienteResponse toResponse(Cliente entity) {
        return clienteMapper.toResponse(entity);
    }

    @Override
    protected String getNotFoundMessage() {
        return AppConstants.CLIENT_NOT_FOUND;
    }

    private void validarIdentificacionUnica(String identificacion) {
        if (clienteRepository.existsByIdentificacion(identificacion)) {
            throw new BusinessException(String.format(AppConstants.IDENTIFICATION_ALREADY_EXISTS, identificacion));
        }
    }
}


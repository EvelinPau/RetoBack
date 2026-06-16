package com.retoback.api.dto.mapper;

import com.retoback.api.dto.cliente.ClienteRequest;
import com.retoback.api.dto.cliente.ClienteResponse;
import com.retoback.api.dto.cliente.ClienteUpdateRequest;
import com.retoback.api.entity.Cliente;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants.ComponentModel;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = ComponentModel.SPRING, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface ClienteMapper {

    @Mapping(target = "clienteId", source = "personaId")
    ClienteResponse toResponse(Cliente entity);

    @Mapping(target = "personaId", ignore = true)
    @Mapping(target = "estado", expression = "java(request.estado() != null ? request.estado() : true)")
    Cliente toEntity(ClienteRequest request);

    @Mapping(target = "personaId", ignore = true)
    void updateEntity(ClienteRequest request, @MappingTarget Cliente entity);

    @Mapping(target = "personaId", ignore = true)
    void updateEntity(ClienteUpdateRequest request, @MappingTarget Cliente entity);
}





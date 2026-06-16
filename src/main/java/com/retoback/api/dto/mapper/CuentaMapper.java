package com.retoback.api.dto.mapper;

import com.retoback.api.dto.cuenta.CuentaRequest;
import com.retoback.api.dto.cuenta.CuentaResponse;
import com.retoback.api.dto.cuenta.CuentaUpdateRequest;
import com.retoback.api.entity.Cuenta;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants.ComponentModel;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = ComponentModel.SPRING, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface CuentaMapper {

    @Mapping(target = "clienteId", source = "cliente.personaId")
    CuentaResponse toResponse(Cuenta entity);

    @Mapping(target = "cuentaId", ignore = true)
    @Mapping(target = "cliente", ignore = true)
    @Mapping(target = "saldoDisponible", source = "saldoInicial")
    @Mapping(target = "estado", defaultValue = "true")
    Cuenta toEntity(CuentaRequest request);

    @Mapping(target = "cuentaId", ignore = true)
    @Mapping(target = "cliente", ignore = true)
    @Mapping(target = "saldoDisponible", ignore = true)
    void updateEntity(CuentaRequest request, @MappingTarget Cuenta entity);

    @Mapping(target = "cuentaId", ignore = true)
    @Mapping(target = "cliente", ignore = true)
    @Mapping(target = "saldoDisponible", ignore = true)
    void updateEntity(CuentaUpdateRequest request, @MappingTarget Cuenta entity);
}


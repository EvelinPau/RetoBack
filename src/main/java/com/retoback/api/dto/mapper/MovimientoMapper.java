package com.retoback.api.dto.mapper;

import com.retoback.api.dto.movimiento.MovimientoResponse;
import com.retoback.api.entity.Movimiento;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants.ComponentModel;
import org.mapstruct.Mapping;

@Mapper(componentModel = ComponentModel.SPRING)
public interface MovimientoMapper {

    @Mapping(target = "cuentaId", source = "cuenta.cuentaId")
    MovimientoResponse toResponse(Movimiento entity);
}


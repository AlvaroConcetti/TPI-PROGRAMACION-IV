package com.prode.mapper;

import com.prode.dto.equipo.EquipoRequest;
import com.prode.dto.equipo.EquipoResponse;
import com.prode.model.Equipo;

public final class EquipoMapper {

    private EquipoMapper() {

    }

    public static Equipo toEntity(EquipoRequest dto) {
        return Equipo.builder()
                .nombre(dto.getNombre().trim())
                .build();
    }

    public static EquipoResponse toResponse(Equipo equipo) {
        return EquipoResponse.builder()
                .id(equipo.getId())
                .nombre(equipo.getNombre())
                .build();
    }
}

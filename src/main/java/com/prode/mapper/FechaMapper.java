package com.prode.mapper;

import com.prode.dto.fecha.FechaResponse;
import com.prode.model.Fecha;

public final class FechaMapper {

    private FechaMapper() {

    }

    public static FechaResponse toResponse(Fecha fecha, int cantidadPartidos) {
        return FechaResponse.builder()
                .id(fecha.getId())
                .nombre(fecha.getNombre())
                .estado(fecha.getEstado().name())
                .estadoLabel(fecha.getEstado().getEtiqueta())
                .cantidadPartidos(cantidadPartidos)
                .build();
    }
}

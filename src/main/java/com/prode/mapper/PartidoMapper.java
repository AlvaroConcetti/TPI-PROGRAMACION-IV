package com.prode.mapper;

import com.prode.common.FechaUtil;
import com.prode.common.ResultadoUtil;
import com.prode.dto.partido.PartidoRequest;
import com.prode.dto.partido.PartidoResponse;
import com.prode.model.Equipo;
import com.prode.model.Fecha;
import com.prode.model.Partido;

public final class PartidoMapper {

    private PartidoMapper() {

    }

    public static Partido toEntity(PartidoRequest dto, Fecha fecha, Equipo local, Equipo visitante) {
        return Partido.builder()
                .fecha(fecha)
                .equipoLocal(local)
                .equipoVisitante(visitante)
                .fechaHoraInicio(dto.getFechaHoraInicio())
                .build();
    }

    public static PartidoResponse toResponse(Partido partido) {
        return PartidoResponse.builder()
                .id(partido.getId())
                .fechaId(partido.getFecha().getId())
                .fechaNombre(partido.getFecha().getNombre())
                .equipoLocal(EquipoMapper.toResponse(partido.getEquipoLocal()))
                .equipoVisitante(EquipoMapper.toResponse(partido.getEquipoVisitante()))
                .fechaHoraInicio(partido.getFechaHoraInicio())
                .inicioTexto(FechaUtil.formatear(partido.getFechaHoraInicio()))
                .estado(partido.getEstado().name())
                .estadoLabel(partido.getEstado().getEtiqueta())
                .golesLocalReal(partido.getGolesLocalReal())
                .golesVisitanteReal(partido.getGolesVisitanteReal())
                .resultadoReal(partido.getResultadoReal() != null ? partido.getResultadoReal().name() : null)
                .resultadoTexto(ResultadoUtil.texto(partido))
                .build();
    }
}

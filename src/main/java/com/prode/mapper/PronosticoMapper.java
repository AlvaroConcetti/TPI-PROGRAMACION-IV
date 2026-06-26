package com.prode.mapper;

import com.prode.common.ResultadoUtil;
import com.prode.dto.pronostico.PronosticoAjenoResponse;
import com.prode.dto.pronostico.PronosticoResponse;
import com.prode.model.Partido;
import com.prode.model.Pronostico;

public final class PronosticoMapper {

    private PronosticoMapper() {

    }

    public static PronosticoResponse toResponse(Pronostico pronostico) {
        Partido partido = pronostico.getPartido();
        return PronosticoResponse.builder()
                .id(pronostico.getId())
                .partidoId(partido.getId())
                .fecha(partido.getFecha().getNombre())
                .partido(partido.getEquipoLocal().getNombre() + " vs " + partido.getEquipoVisitante().getNombre())
                .resultadoFinalTexto(ResultadoUtil.texto(partido))
                .fechaHoraInicio(partido.getFechaHoraInicio())
                .estadoPartido(partido.getEstado().name())
                .golesLocalPred(pronostico.getGolesLocalPred())
                .golesVisitantePred(pronostico.getGolesVisitantePred())
                .golesLocalReal(partido.getGolesLocalReal())
                .golesVisitanteReal(partido.getGolesVisitanteReal())
                .puntosObtenidos(pronostico.getPuntosObtenidos())
                .fechaCreacion(pronostico.getFechaCreacion())
                .build();
    }

    public static PronosticoAjenoResponse toAjenoResponse(Pronostico pronostico) {
        return PronosticoAjenoResponse.builder()
                .usuario(pronostico.getUsuario().getEmail())
                .golesLocalPred(pronostico.getGolesLocalPred())
                .golesVisitantePred(pronostico.getGolesVisitantePred())
                .build();
    }
}

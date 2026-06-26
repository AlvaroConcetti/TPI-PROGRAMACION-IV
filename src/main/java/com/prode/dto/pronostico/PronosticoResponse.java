package com.prode.dto.pronostico;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PronosticoResponse {

    private Long id;

    private Long partidoId;

    private String fecha;

    private String partido;

    private String resultadoFinalTexto;

    private Instant fechaHoraInicio;

    private String estadoPartido;

    private Integer golesLocalPred;

    private Integer golesVisitantePred;

    private Integer golesLocalReal;

    private Integer golesVisitanteReal;

    private Integer puntosObtenidos;

    private Instant fechaCreacion;
}

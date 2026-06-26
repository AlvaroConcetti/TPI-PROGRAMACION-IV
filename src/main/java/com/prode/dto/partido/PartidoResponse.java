package com.prode.dto.partido;

import java.time.Instant;

import com.prode.dto.equipo.EquipoResponse;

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
public class PartidoResponse {

    private Long id;

    private Long fechaId;

    private String fechaNombre;

    private EquipoResponse equipoLocal;

    private EquipoResponse equipoVisitante;

    private Instant fechaHoraInicio;

    private String inicioTexto;

    private String estado;

    private String estadoLabel;

    private Integer golesLocalReal;

    private Integer golesVisitanteReal;

    private String resultadoReal;

    private String resultadoTexto;
}

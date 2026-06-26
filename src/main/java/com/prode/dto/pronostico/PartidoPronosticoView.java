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
public class PartidoPronosticoView {

    private Long partidoId;

    private String fechaNombre;

    private String equipoLocal;

    private String equipoVisitante;

    private Instant fechaHoraInicio;

    private String inicio;

    private String estadoPartido;

    // Resultado final ya formateado (ej. "2 - 1" o "—" si no se cargo).
    private String resultado;

    private boolean abierto;

    private Integer miGolesLocal;

    private Integer miGolesVisitante;
}

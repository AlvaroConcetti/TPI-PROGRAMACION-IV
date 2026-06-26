package com.prode.dto.partido;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PartidoUpdateRequest {

    private Long fechaId;

    private Long equipoLocalId;

    private Long equipoVisitanteId;

    private Instant fechaHoraInicio;
}

package com.prode.dto.partido;

import java.time.Instant;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PartidoRequest {

    @NotNull(message = "La fecha es requerida")
    private Long fechaId;

    @NotNull(message = "El equipo local es requerido")
    private Long equipoLocalId;

    @NotNull(message = "El equipo visitante es requerido")
    private Long equipoVisitanteId;

    @NotNull(message = "La fecha y hora de inicio es requerida")
    private Instant fechaHoraInicio;
}

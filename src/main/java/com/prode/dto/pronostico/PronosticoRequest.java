package com.prode.dto.pronostico;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PronosticoRequest {

    @NotNull(message = "El partido es requerido")
    private Long partidoId;

    @NotNull(message = "Los goles del local son requeridos")
    @Min(value = 0, message = "Los goles no pueden ser negativos")
    private Integer golesLocalPred;

    @NotNull(message = "Los goles del visitante son requeridos")
    @Min(value = 0, message = "Los goles no pueden ser negativos")
    private Integer golesVisitantePred;
}

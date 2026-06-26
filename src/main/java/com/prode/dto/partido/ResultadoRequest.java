package com.prode.dto.partido;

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
public class ResultadoRequest {

    @NotNull(message = "Los goles del local son requeridos")
    @Min(value = 0, message = "Los goles no pueden ser negativos")
    private Integer golesLocalReal;

    @NotNull(message = "Los goles del visitante son requeridos")
    @Min(value = 0, message = "Los goles no pueden ser negativos")
    private Integer golesVisitanteReal;

    @Min(value = 0, message = "Los goles no pueden ser negativos")
    private Integer golesLocalDesempate;

    @Min(value = 0, message = "Los goles no pueden ser negativos")
    private Integer golesVisitanteDesempate;
}

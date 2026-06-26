package com.prode.dto.pronostico;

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
public class PronosticoAjenoResponse {

    private String usuario;

    private Integer golesLocalPred;

    private Integer golesVisitantePred;
}

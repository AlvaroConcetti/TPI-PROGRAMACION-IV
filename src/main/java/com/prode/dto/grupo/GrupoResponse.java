package com.prode.dto.grupo;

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
public class GrupoResponse {

    private Long id;

    private String nombre;

    private String codigoInvitacion;

    private int cantidadMiembros;
}

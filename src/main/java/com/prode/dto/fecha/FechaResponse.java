package com.prode.dto.fecha;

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
public class FechaResponse {

    private Long id;

    private String nombre;

    private String estado;

    private String estadoLabel;

    private int cantidadPartidos;
}

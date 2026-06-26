package com.prode.common.enums;

import lombok.Getter;

// Estados de un partido. La etiqueta es el texto que se muestra en pantalla.
@Getter
public enum EstadoPartido {
    POR_JUGARSE("Por jugarse"),
    EN_JUEGO("En juego"),
    TIEMPO_EXTRA("Tiempo extra"),
    PENALES("Penales"),
    FINALIZADO("Finalizado");

    private final String etiqueta;

    EstadoPartido(String etiqueta) {
        this.etiqueta = etiqueta;
    }
}

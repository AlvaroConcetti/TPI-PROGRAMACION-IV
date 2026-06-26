package com.prode.common.enums;

import lombok.Getter;

// Estado de una jornada. No se edita a mano: lo calcula el backend.
@Getter
public enum EstadoFecha {
    PROGRAMADA("Programada"),
    EN_JUEGO("En juego"),
    FINALIZADA("Finalizada");

    private final String etiqueta;

    EstadoFecha(String etiqueta) {
        this.etiqueta = etiqueta;
    }
}

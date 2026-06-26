package com.prode.common.enums;

import lombok.Getter;

// Como se definio el partido. El Prode siempre puntua los 90'; esto es informativo.
@Getter
public enum Desenlace {
    NORMAL(""),
    TIEMPO_EXTRA("TE"),
    PENALES("PEN");

    private final String abreviatura;

    Desenlace(String abreviatura) {
        this.abreviatura = abreviatura;
    }
}

package com.prode.common.enums;

// Quien gano segun un marcador: local, empate o visitante.
public enum Tendencia {
    LOCAL,
    EMPATE,
    VISITANTE;

    public static Tendencia desde(int golesLocal, int golesVisitante) {
        if (golesLocal > golesVisitante) {
            return LOCAL;
        }
        if (golesLocal < golesVisitante) {
            return VISITANTE;
        }
        return EMPATE;
    }
}

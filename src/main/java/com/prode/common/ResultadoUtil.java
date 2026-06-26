package com.prode.common;

import com.prode.common.enums.Desenlace;
import com.prode.model.Partido;

public final class ResultadoUtil {

    private ResultadoUtil() {

    }

    public static String texto(Partido partido) {
        if (partido.getGolesLocalReal() == null) {
            return "—";
        }
        String base = partido.getGolesLocalReal() + " - " + partido.getGolesVisitanteReal();
        if (partido.getDesenlace() != null
                && partido.getDesenlace() != Desenlace.NORMAL
                && partido.getGolesLocalDesempate() != null) {
            base += " · " + partido.getDesenlace().getAbreviatura()
                    + " (" + partido.getGolesLocalDesempate()
                    + "-" + partido.getGolesVisitanteDesempate() + ")";
        }
        return base;
    }
}

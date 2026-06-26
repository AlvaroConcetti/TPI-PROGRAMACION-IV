package com.prode.common;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

public final class FechaUtil {

    private static final DateTimeFormatter PATRON = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // Zona en la que se muestran las fechas. Se setea al arrancar desde config.
    // El almacenamiento sigue siendo en UTC.
    private static ZoneId zona = ZoneOffset.UTC;

    private FechaUtil() {

    }

    public static void setZona(ZoneId nueva) {
        zona = nueva;
    }

    public static ZoneId getZona() {
        return zona;
    }

    public static String formatear(Instant instante) {
        return instante == null ? "" : PATRON.withZone(zona).format(instante);
    }
}

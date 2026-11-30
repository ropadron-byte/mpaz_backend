package com.mpaz.backend.util;

import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * La base de datos guarda hora local de Chile. La API entrega epoch millis para que
 * Android pueda interpretarlos sin ambigüedad de zona horaria.
 */
public final class Fechas {

    public static final ZoneId ZONA = ZoneId.of("America/Santiago");

    private Fechas() {
    }

    public static LocalDateTime ahora() {
        return LocalDateTime.now(ZONA);
    }

    public static long aMillis(LocalDateTime fecha) {
        return fecha.atZone(ZONA).toInstant().toEpochMilli();
    }

    public static Long aMillisONull(LocalDateTime fecha) {
        return fecha == null ? null : aMillis(fecha);
    }
}

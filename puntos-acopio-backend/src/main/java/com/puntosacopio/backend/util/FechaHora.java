package com.puntosacopio.backend.util;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

public final class FechaHora {

    private FechaHora() {}

    // El servidor de Render corre en UTC. Guardamos siempre en UTC
    // para que las fechas no dependan de la zona horaria de la máquina.
    public static LocalDateTime ahoraUtc() {
        return LocalDateTime.now(ZoneOffset.UTC);
    }
}

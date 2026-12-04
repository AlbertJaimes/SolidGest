package com.puntosacopio.backend.entity;

public enum DiaSemana {
    LUNES,
    MARTES,
    MIERCOLES, // Sin tilde: los ENUM en PostgreSQL/Java no usan acentos por convención,
    JUEVES,    // y así coincide exactamente con lo definido en tu script SQL
    VIERNES,
    SABADO,
    DOMINGO
}

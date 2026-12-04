package com.puntosacopio.backend.dto;

import java.time.LocalTime;

// Lo que el responsable envía para crear/actualizar UN horario (un día específico)
public class HorarioRequest {

    private String diaSemana; // Ej: "LUNES" — debe coincidir con los valores del enum DiaSemana
    private LocalTime horaApertura;
    private LocalTime horaCierre;
    private Boolean cerrado;

    public HorarioRequest() {}

    // --- Getters y Setters ---
    public String getDiaSemana() { return diaSemana; }
    public void setDiaSemana(String diaSemana) { this.diaSemana = diaSemana; }

    public LocalTime getHoraApertura() { return horaApertura; }
    public void setHoraApertura(LocalTime horaApertura) { this.horaApertura = horaApertura; }

    public LocalTime getHoraCierre() { return horaCierre; }
    public void setHoraCierre(LocalTime horaCierre) { this.horaCierre = horaCierre; }

    public Boolean getCerrado() { return cerrado; }
    public void setCerrado(Boolean cerrado) { this.cerrado = cerrado; }
}
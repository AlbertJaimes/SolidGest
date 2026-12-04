package com.puntosacopio.backend.dto;

import java.time.LocalTime;

public class HorarioResponse {

    private String diaSemana;
    private LocalTime horaApertura;
    private LocalTime horaCierre;
    private Boolean cerrado;

    public HorarioResponse() {}

    public HorarioResponse(String diaSemana, LocalTime horaApertura, LocalTime horaCierre, Boolean cerrado) {
        this.diaSemana = diaSemana;
        this.horaApertura = horaApertura;
        this.horaCierre = horaCierre;
        this.cerrado = cerrado;
    }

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
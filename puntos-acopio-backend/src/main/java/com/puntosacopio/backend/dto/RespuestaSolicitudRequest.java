package com.puntosacopio.backend.dto;

// Lo que el administrador envía al aprobar o rechazar una solicitud.
// observacionAdmin es opcional en ambos casos (puede aprobar sin comentario),
// pero es buena práctica exigirlo al rechazar — eso lo validamos en el Service
public class RespuestaSolicitudRequest {

    private String observacionAdmin;

    public RespuestaSolicitudRequest() {}

    public String getObservacionAdmin() { return observacionAdmin; }
    public void setObservacionAdmin(String observacionAdmin) { this.observacionAdmin = observacionAdmin; }
}
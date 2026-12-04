package com.puntosacopio.backend.dto;

import java.time.LocalDateTime;

public class SolicitudSuministroResponse {

    private Long id;
    private String usuarioNombre;
    private String nombrePropuesto;
    private String categoriaNombre; // Puede ser null si no sugirió ninguna
    private String descripcion;
    private String estado;
    private String observacionAdmin;
    private LocalDateTime fechaSolicitud;
    private LocalDateTime fechaRespuesta;

    public SolicitudSuministroResponse() {}

    // --- Getters y Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsuarioNombre() { return usuarioNombre; }
    public void setUsuarioNombre(String usuarioNombre) { this.usuarioNombre = usuarioNombre; }

    public String getNombrePropuesto() { return nombrePropuesto; }
    public void setNombrePropuesto(String nombrePropuesto) { this.nombrePropuesto = nombrePropuesto; }

    public String getCategoriaNombre() { return categoriaNombre; }
    public void setCategoriaNombre(String categoriaNombre) { this.categoriaNombre = categoriaNombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getObservacionAdmin() { return observacionAdmin; }
    public void setObservacionAdmin(String observacionAdmin) { this.observacionAdmin = observacionAdmin; }

    public LocalDateTime getFechaSolicitud() { return fechaSolicitud; }
    public void setFechaSolicitud(LocalDateTime fechaSolicitud) { this.fechaSolicitud = fechaSolicitud; }

    public LocalDateTime getFechaRespuesta() { return fechaRespuesta; }
    public void setFechaRespuesta(LocalDateTime fechaRespuesta) { this.fechaRespuesta = fechaRespuesta; }
}
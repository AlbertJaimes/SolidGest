package com.puntosacopio.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class NecesidadResponse {
    private Long id;
    private Long puntoId;
    private String puntoNombre;
    private String suministroNombre;
    private String presentacionNombre;
    private BigDecimal cantidadNecesaria;
    private String unidadAbreviatura;
    private String prioridad;
    private String estado;
    private String descripcion;
    private LocalDateTime fechaCreacion;

    public NecesidadResponse() {}

    // --- Getters y Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getPuntoId() { return puntoId; }
    public void setPuntoId(Long puntoId) { this.puntoId = puntoId; }

    public String getPuntoNombre() { return puntoNombre; }
    public void setPuntoNombre(String puntoNombre) { this.puntoNombre = puntoNombre; }

    public String getSuministroNombre() { return suministroNombre; }
    public void setSuministroNombre(String suministroNombre) { this.suministroNombre = suministroNombre; }

    public String getPresentacionNombre() { return presentacionNombre; }
    public void setPresentacionNombre(String presentacionNombre) { this.presentacionNombre = presentacionNombre; }

    public BigDecimal getCantidadNecesaria() { return cantidadNecesaria; }
    public void setCantidadNecesaria(BigDecimal cantidadNecesaria) { this.cantidadNecesaria = cantidadNecesaria; }

    public String getUnidadAbreviatura() { return unidadAbreviatura; }
    public void setUnidadAbreviatura(String unidadAbreviatura) { this.unidadAbreviatura = unidadAbreviatura; }

    public String getPrioridad() { return prioridad; }
    public void setPrioridad(String prioridad) { this.prioridad = prioridad; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }
}
package com.puntosacopio.backend.dto;

import java.math.BigDecimal;

public class NecesidadRequest {
    private Long presentacionId;
    private BigDecimal cantidadNecesaria;
    private String prioridad; // "BAJA", "MEDIA", "ALTA", "URGENTE"
    private String descripcion;

    public NecesidadRequest() {}

    public Long getPresentacionId() { return presentacionId; }
    public void setPresentacionId(Long presentacionId) { this.presentacionId = presentacionId; }

    public BigDecimal getCantidadNecesaria() { return cantidadNecesaria; }
    public void setCantidadNecesaria(BigDecimal cantidadNecesaria) { this.cantidadNecesaria = cantidadNecesaria; }

    public String getPrioridad() { return prioridad; }
    public void setPrioridad(String prioridad) { this.prioridad = prioridad; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
}
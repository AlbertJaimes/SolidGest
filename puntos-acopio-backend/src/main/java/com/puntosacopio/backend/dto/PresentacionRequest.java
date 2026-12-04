package com.puntosacopio.backend.dto;

import java.math.BigDecimal;

public class PresentacionRequest {
    private Long suministroId;
    private String nombre;
    private BigDecimal cantidad;
    private Long unidadId;
    private BigDecimal factorConversion;

    public PresentacionRequest() {}

    public Long getSuministroId() { return suministroId; }
    public void setSuministroId(Long suministroId) { this.suministroId = suministroId; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public BigDecimal getCantidad() { return cantidad; }
    public void setCantidad(BigDecimal cantidad) { this.cantidad = cantidad; }

    public Long getUnidadId() { return unidadId; }
    public void setUnidadId(Long unidadId) { this.unidadId = unidadId; }

    public BigDecimal getFactorConversion() { return factorConversion; }
    public void setFactorConversion(BigDecimal factorConversion) { this.factorConversion = factorConversion; }
}
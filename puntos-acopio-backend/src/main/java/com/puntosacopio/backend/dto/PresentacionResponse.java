package com.puntosacopio.backend.dto;

import java.math.BigDecimal;

public class PresentacionResponse {
    private Long id;
    private String nombre;
    private BigDecimal cantidad;
    private String unidadAbreviatura;
    private BigDecimal factorConversion;
    private Boolean activo;

    public PresentacionResponse() {}

    public PresentacionResponse(Long id, String nombre, BigDecimal cantidad,
                                 String unidadAbreviatura, BigDecimal factorConversion, Boolean activo) {
        this.id = id;
        this.nombre = nombre;
        this.cantidad = cantidad;
        this.unidadAbreviatura = unidadAbreviatura;
        this.factorConversion = factorConversion;
        this.activo = activo;
    }

    // --- Getters y Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public BigDecimal getCantidad() { return cantidad; }
    public void setCantidad(BigDecimal cantidad) { this.cantidad = cantidad; }

    public String getUnidadAbreviatura() { return unidadAbreviatura; }
    public void setUnidadAbreviatura(String unidadAbreviatura) { this.unidadAbreviatura = unidadAbreviatura; }

    public BigDecimal getFactorConversion() { return factorConversion; }
    public void setFactorConversion(BigDecimal factorConversion) { this.factorConversion = factorConversion; }

    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }
}
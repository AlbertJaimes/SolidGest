package com.puntosacopio.backend.dto;

import java.math.BigDecimal;

public class InventarioResponse {

    private Long id;
    private Long presentacionId;
    private String suministroNombre;
    private String presentacionNombre;
    private BigDecimal cantidad;
    private String unidadPresentacionAbreviatura;
    private BigDecimal cantidadBase;
    private String unidadBaseAbreviatura;

    public InventarioResponse() {}

    // --- Getters y Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getPresentacionId() { return presentacionId; }
    public void setPresentacionId(Long presentacionId) { this.presentacionId = presentacionId; }

    public String getSuministroNombre() { return suministroNombre; }
    public void setSuministroNombre(String suministroNombre) { this.suministroNombre = suministroNombre; }

    public String getPresentacionNombre() { return presentacionNombre; }
    public void setPresentacionNombre(String presentacionNombre) { this.presentacionNombre = presentacionNombre; }

    public BigDecimal getCantidad() { return cantidad; }
    public void setCantidad(BigDecimal cantidad) { this.cantidad = cantidad; }

    public String getUnidadPresentacionAbreviatura() { return unidadPresentacionAbreviatura; }
    public void setUnidadPresentacionAbreviatura(String unidadPresentacionAbreviatura) { this.unidadPresentacionAbreviatura = unidadPresentacionAbreviatura; }

    public BigDecimal getCantidadBase() { return cantidadBase; }
    public void setCantidadBase(BigDecimal cantidadBase) { this.cantidadBase = cantidadBase; }

    public String getUnidadBaseAbreviatura() { return unidadBaseAbreviatura; }
    public void setUnidadBaseAbreviatura(String unidadBaseAbreviatura) { this.unidadBaseAbreviatura = unidadBaseAbreviatura; }
}
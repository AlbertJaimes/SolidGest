package com.puntosacopio.backend.dto;

import java.math.BigDecimal;

// Lo que el responsable envía para registrar un movimiento de inventario
public class MovimientoRequest {

    private Long presentacionId;
    private String tipo; // "ENTRADA", "SALIDA" o "AJUSTE"
    private BigDecimal cantidad;
    private String motivo;
    private String observacion;

    public MovimientoRequest() {}

    // --- Getters y Setters ---
    public Long getPresentacionId() { return presentacionId; }
    public void setPresentacionId(Long presentacionId) { this.presentacionId = presentacionId; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public BigDecimal getCantidad() { return cantidad; }
    public void setCantidad(BigDecimal cantidad) { this.cantidad = cantidad; }

    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }

    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }
}
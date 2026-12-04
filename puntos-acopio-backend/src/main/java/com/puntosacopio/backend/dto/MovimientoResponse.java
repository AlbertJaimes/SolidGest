package com.puntosacopio.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// Representa una fila del historial de movimientos, para mostrar
// al responsable qué ha pasado con su inventario a lo largo del tiempo
public class MovimientoResponse {

    private Long id;
    private String presentacionNombre;
    private String tipo;
    private BigDecimal cantidad;
    private BigDecimal cantidadBase;
    private String motivo;
    private String observacion;
    private String usuarioNombre;
    private LocalDateTime fechaMovimiento;

    public MovimientoResponse() {}

    public MovimientoResponse(Long id, String presentacionNombre, String tipo, BigDecimal cantidad,
                               BigDecimal cantidadBase, String motivo, String observacion,
                               String usuarioNombre, LocalDateTime fechaMovimiento) {
        this.id = id;
        this.presentacionNombre = presentacionNombre;
        this.tipo = tipo;
        this.cantidad = cantidad;
        this.cantidadBase = cantidadBase;
        this.motivo = motivo;
        this.observacion = observacion;
        this.usuarioNombre = usuarioNombre;
        this.fechaMovimiento = fechaMovimiento;
    }

    // --- Getters y Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getPresentacionNombre() { return presentacionNombre; }
    public void setPresentacionNombre(String presentacionNombre) { this.presentacionNombre = presentacionNombre; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public BigDecimal getCantidad() { return cantidad; }
    public void setCantidad(BigDecimal cantidad) { this.cantidad = cantidad; }

    public BigDecimal getCantidadBase() { return cantidadBase; }
    public void setCantidadBase(BigDecimal cantidadBase) { this.cantidadBase = cantidadBase; }

    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }

    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }

    public String getUsuarioNombre() { return usuarioNombre; }
    public void setUsuarioNombre(String usuarioNombre) { this.usuarioNombre = usuarioNombre; }

    public LocalDateTime getFechaMovimiento() { return fechaMovimiento; }
    public void setFechaMovimiento(LocalDateTime fechaMovimiento) { this.fechaMovimiento = fechaMovimiento; }
}
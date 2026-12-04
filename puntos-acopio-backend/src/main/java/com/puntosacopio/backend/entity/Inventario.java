package com.puntosacopio.backend.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "inventario")
public class Inventario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // A qué punto de acopio pertenece este registro de inventario
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "punto_id", nullable = false)
    private PuntoAcopio punto;

    // Qué presentación específica de suministro se está inventariando
    // (ej: no "Agua" en general, sino específicamente "Botella 500 ML")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "presentacion_id", nullable = false)
    private PresentacionSuministro presentacion;

    // Cantidad tal como se registra en la unidad de la presentación
    // Ej: 20 (botellas de 500 ML)
    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal cantidad = BigDecimal.ZERO;

    // Cantidad ya convertida a la unidad base del suministro, usando factor_conversion
    // Ej: 20 botellas × 0.5 (factor) = 10 L en total
    // El backend será el responsable de calcular este valor, nunca el usuario directamente
    @Column(name = "cantidad_base", nullable = false, precision = 15, scale = 6)
    private BigDecimal cantidadBase = BigDecimal.ZERO;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_actualizacion", nullable = false)
    private LocalDateTime fechaActualizacion;

    public Inventario() {}

    // --- Getters y Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public PuntoAcopio getPunto() { return punto; }
    public void setPunto(PuntoAcopio punto) { this.punto = punto; }

    public PresentacionSuministro getPresentacion() { return presentacion; }
    public void setPresentacion(PresentacionSuministro presentacion) { this.presentacion = presentacion; }

    public BigDecimal getCantidad() { return cantidad; }
    public void setCantidad(BigDecimal cantidad) { this.cantidad = cantidad; }

    public BigDecimal getCantidadBase() { return cantidadBase; }
    public void setCantidadBase(BigDecimal cantidadBase) { this.cantidadBase = cantidadBase; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public LocalDateTime getFechaActualizacion() { return fechaActualizacion; }
    public void setFechaActualizacion(LocalDateTime fechaActualizacion) { this.fechaActualizacion = fechaActualizacion; }
}
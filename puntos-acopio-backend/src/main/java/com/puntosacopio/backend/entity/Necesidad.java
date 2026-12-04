package com.puntosacopio.backend.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "necesidad")
public class Necesidad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // A qué punto de acopio pertenece esta necesidad
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "punto_id", nullable = false)
    private PuntoAcopio punto;

    // Qué presentación concreta de suministro se necesita
    // (ej: no "Agua" en general, sino "Garrafa 5 L" específicamente)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "presentacion_id", nullable = false)
    private PresentacionSuministro presentacion;

    // Cuánto se necesita, en la unidad de la presentación
    @Column(name = "cantidad_necesaria", nullable = false, precision = 12, scale = 3)
    private BigDecimal cantidadNecesaria;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(nullable = false, columnDefinition = "prioridad_necesidad")
    private PrioridadNecesidad prioridad = PrioridadNecesidad.MEDIA; // Valor por defecto, igual que el DEFAULT de la BD

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(nullable = false, columnDefinition = "estado_necesidad")
    private EstadoNecesidad estado = EstadoNecesidad.ACTIVA;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_actualizacion", nullable = false)
    private LocalDateTime fechaActualizacion;

    public Necesidad() {}

    // --- Getters y Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public PuntoAcopio getPunto() { return punto; }
    public void setPunto(PuntoAcopio punto) { this.punto = punto; }

    public PresentacionSuministro getPresentacion() { return presentacion; }
    public void setPresentacion(PresentacionSuministro presentacion) { this.presentacion = presentacion; }

    public BigDecimal getCantidadNecesaria() { return cantidadNecesaria; }
    public void setCantidadNecesaria(BigDecimal cantidadNecesaria) { this.cantidadNecesaria = cantidadNecesaria; }

    public PrioridadNecesidad getPrioridad() { return prioridad; }
    public void setPrioridad(PrioridadNecesidad prioridad) { this.prioridad = prioridad; }

    public EstadoNecesidad getEstado() { return estado; }
    public void setEstado(EstadoNecesidad estado) { this.estado = estado; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public LocalDateTime getFechaActualizacion() { return fechaActualizacion; }
    public void setFechaActualizacion(LocalDateTime fechaActualizacion) { this.fechaActualizacion = fechaActualizacion; }
}
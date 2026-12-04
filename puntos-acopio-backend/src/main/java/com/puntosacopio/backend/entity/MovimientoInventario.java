package com.puntosacopio.backend.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "movimiento_inventario")
public class MovimientoInventario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // A qué registro de inventario afecta este movimiento
    // (cada movimiento queda ligado a UN inventario específico, no al punto en general)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inventario_id", nullable = false)
    private Inventario inventario;

    // Quién realizó el movimiento (siempre será el RESPONSABLE del punto,
    // pero lo guardamos como Usuario genérico porque la tabla "usuario" no distingue
    // entidades separadas por rol, solo un campo "rol")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(nullable = false, columnDefinition = "tipo_movimiento")
    private TipoMovimiento tipo;

    // Cantidad del movimiento en la unidad de la presentación (ej: 5 botellas)
    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal cantidad;

    // La misma cantidad, ya convertida a unidad base (ej: 2.5 L si eran botellas de 500 ML)
    @Column(name = "cantidad_base", nullable = false, precision = 15, scale = 6)
    private BigDecimal cantidadBase;

    // Motivo corto y opcional del movimiento (ej: "Entrega a familia afectada")
    @Column(length = 255)
    private String motivo;

    // Observación más larga y opcional, para detalles adicionales
    @Column(columnDefinition = "TEXT")
    private String observacion;

    @Column(name = "fecha_movimiento", nullable = false, updatable = false)
    private LocalDateTime fechaMovimiento;

    public MovimientoInventario() {}

    // --- Getters y Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Inventario getInventario() { return inventario; }
    public void setInventario(Inventario inventario) { this.inventario = inventario; }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }

    public TipoMovimiento getTipo() { return tipo; }
    public void setTipo(TipoMovimiento tipo) { this.tipo = tipo; }

    public BigDecimal getCantidad() { return cantidad; }
    public void setCantidad(BigDecimal cantidad) { this.cantidad = cantidad; }

    public BigDecimal getCantidadBase() { return cantidadBase; }
    public void setCantidadBase(BigDecimal cantidadBase) { this.cantidadBase = cantidadBase; }

    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }

    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }

    public LocalDateTime getFechaMovimiento() { return fechaMovimiento; }
    public void setFechaMovimiento(LocalDateTime fechaMovimiento) { this.fechaMovimiento = fechaMovimiento; }
}
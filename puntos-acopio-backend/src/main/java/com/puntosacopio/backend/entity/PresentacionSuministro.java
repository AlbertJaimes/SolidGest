package com.puntosacopio.backend.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "presentacion_suministro")
public class PresentacionSuministro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Un suministro (ej: "Agua") puede tener varias presentaciones
    // (ej: "Botella 500 ML", "Botella 1 L", "Garrafa 5 L")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "suministro_id", nullable = false)
    private Suministro suministro;

    // Ej: "Botella 500 ML", "Garrafa 5 L"
    // Nota: tu script tiene UNIQUE(suministro_id, nombre), no UNIQUE simple en nombre,
    // así que dos suministros distintos SÍ pueden tener una presentación con el mismo nombre
    @Column(nullable = false, length = 100)
    private String nombre;

    // Cantidad numérica de esa presentación en su propia unidad
    // Ej: para "Botella 500 ML" -> cantidad = 500, unidad = Mililitro
    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal cantidad;

    // La unidad EN LA QUE VIENE la presentación (puede ser distinta a la unidad base del suministro)
    // Ej: presentación en Mililitros, pero la unidad base del suministro "Agua" es Litros
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "unidad_id", nullable = false)
    private UnidadMedida unidad;

    @Column(nullable = false)
    private Boolean activo = true;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;
    // Nota: esta tabla NO tiene "fecha_actualizacion" en tu script SQL,
    // por eso aquí tampoco la agregamos (igual que pasó con UnidadMedida)

    // factor_conversion: el valor clave para normalizar cantidades a la unidad base
    // del suministro. Se agregó con un ALTER TABLE en tu script, por eso puede
    // parecer "aparte", pero es una columna más de esta misma tabla.
    // Ejemplo práctico:
    //   Suministro "Agua", unidad base = Litro
    //   Presentación "Botella 500 ML" -> factor_conversion = 0.5 (porque 500 ML = 0.5 L)
    //   Presentación "Garrafa 5 L"    -> factor_conversion = 5   (porque ya está en litros)
    // Cuando un responsable registre "2 garrafas", el backend calculará:
    //   cantidad_base = cantidad registrada (2) × factor_conversion (5) = 10 L
    @Column(name = "factor_conversion", nullable = false, precision = 12, scale = 6)
    private BigDecimal factorConversion = BigDecimal.ONE; // Por defecto 1, igual que el DEFAULT de la BD

    public PresentacionSuministro() {}

    // --- Getters y Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Suministro getSuministro() { return suministro; }
    public void setSuministro(Suministro suministro) { this.suministro = suministro; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public BigDecimal getCantidad() { return cantidad; }
    public void setCantidad(BigDecimal cantidad) { this.cantidad = cantidad; }

    public UnidadMedida getUnidad() { return unidad; }
    public void setUnidad(UnidadMedida unidad) { this.unidad = unidad; }

    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public BigDecimal getFactorConversion() { return factorConversion; }
    public void setFactorConversion(BigDecimal factorConversion) { this.factorConversion = factorConversion; }
}
package com.puntosacopio.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "suministro")
public class Suministro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // @ManyToOne: muchos suministros pueden pertenecer a la misma categoría
    // (ej: "Agua" y "Gaseosa" pueden estar ambos en la categoría "Bebidas")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_id", nullable = false) // Nombre exacto de la FK en tu tabla "suministro"
    private CategoriaSuministro categoria;

    // Cada suministro tiene UNA unidad base para normalizar cantidades
    // (ej: "Agua" siempre se mide en Litros, sin importar en qué presentación llegó)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "unidad_base_id", nullable = false)
    private UnidadMedida unidadBase;

    // unique = true porque en tu script "nombre" tiene UNIQUE
    // (evita que exista "Agua" dos veces en el catálogo global)
    @Column(nullable = false, unique = true, length = 150)
    private String nombre;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Column(nullable = false)
    private Boolean activo = true;

    // Este campo puede ser NULL en la BD (no lleva nullable = false)
    // porque "creado_por" es opcional: podría ser un suministro inicial
    // insertado directamente en el script, sin un usuario que lo haya solicitado
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creado_por") // FK hacia usuario, pero sin nullable=false porque puede ser NULL
    private Usuario creadoPor;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_actualizacion", nullable = false)
    private LocalDateTime fechaActualizacion;

    public Suministro() {}

    // --- Getters y Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public CategoriaSuministro getCategoria() { return categoria; }
    public void setCategoria(CategoriaSuministro categoria) { this.categoria = categoria; }

    public UnidadMedida getUnidadBase() { return unidadBase; }
    public void setUnidadBase(UnidadMedida unidadBase) { this.unidadBase = unidadBase; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }

    public Usuario getCreadoPor() { return creadoPor; }
    public void setCreadoPor(Usuario creadoPor) { this.creadoPor = creadoPor; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public LocalDateTime getFechaActualizacion() { return fechaActualizacion; }
    public void setFechaActualizacion(LocalDateTime fechaActualizacion) { this.fechaActualizacion = fechaActualizacion; }
}
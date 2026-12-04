package com.puntosacopio.backend.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.LocalDateTime;

@Entity
@Table(name = "unidad_medida")
public class UnidadMedida {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // unique = true: en tu script SQL "nombre" tiene UNIQUE (ej: "Litro", "Kilogramo")
    @Column(nullable = false, unique = true, length = 50)
    private String nombre;

    // La abreviatura también es UNIQUE en tu script (ej: "L", "KG")
    @Column(nullable = false, unique = true, length = 10)
    private String abreviatura;

    @Enumerated(EnumType.STRING) // Guarda el enum como texto ("VOLUMEN"), no como número (0,1,2...)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM) // Necesario porque "tipo_unidad" es un ENUM nativo de PostgreSQL
    @Column(nullable = false, columnDefinition = "tipo_unidad")
    private TipoUnidad tipo;

    @Column(nullable = false)
    private Boolean activo = true; // Valor por defecto en Java, igual que el DEFAULT TRUE de la BD

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    // Nota: en tu script SQL, "unidad_medida" NO tiene columna "fecha_actualizacion"
    // (revisa el CREATE TABLE original) — por eso aquí no la agregamos,
    // a diferencia de Usuario, Organizacion y PuntoAcopio que sí la tienen

    public UnidadMedida() {}

    // --- Getters y Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getAbreviatura() { return abreviatura; }
    public void setAbreviatura(String abreviatura) { this.abreviatura = abreviatura; }

    public TipoUnidad getTipo() { return tipo; }
    public void setTipo(TipoUnidad tipo) { this.tipo = tipo; }

    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }
}
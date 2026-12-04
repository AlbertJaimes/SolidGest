package com.puntosacopio.backend.entity;


import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "organizacion") // Le decimos a JPA que esta clase representa la tabla "organizacion"
public class Organizacion {

    @Id // Marca este campo como la clave primaria (PK) de la tabla
    @GeneratedValue(strategy = GenerationType.IDENTITY) // El valor lo genera PostgreSQL automáticamente (BIGSERIAL), no Java
    private Long id;

    @Column(nullable = false, length = 50) // nullable=false = NOT NULL en la BD; length = tamaño máximo del VARCHAR
    private String tipo; // Ej: fundación, empresa, colectivo, etc. (según lo que definan en el negocio)

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(length = 30)
    private String identificacion; // Ej: NIT o número de identificación legal (puede ser nulo)

    @Column(columnDefinition = "TEXT") // TEXT en vez de VARCHAR porque puede ser un texto largo, sin límite fijo
    private String descripcion;

    @Column(nullable = false)
    private Boolean activo = true; // Valor por defecto en Java; en la BD también tiene DEFAULT TRUE

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    // updatable=false: este valor no se debe modificar después de creado el registro
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_actualizacion", nullable = false)
    private LocalDateTime fechaActualizacion;

    // Constructor vacío: JPA lo necesita obligatoriamente para poder crear instancias por reflexión
    public Organizacion() {}

    // --- Getters y Setters ---
    // Necesarios para que Spring/Jackson puedan leer y escribir estos campos
    // (por ejemplo, al convertir la entidad a JSON en las respuestas de la API)

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getIdentificacion() { return identificacion; }
    public void setIdentificacion(String identificacion) { this.identificacion = identificacion; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public LocalDateTime getFechaActualizacion() { return fechaActualizacion; }
    public void setFechaActualizacion(LocalDateTime fechaActualizacion) { this.fechaActualizacion = fechaActualizacion; }
}
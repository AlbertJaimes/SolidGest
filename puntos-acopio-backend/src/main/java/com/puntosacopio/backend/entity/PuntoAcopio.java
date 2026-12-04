package com.puntosacopio.backend.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.LocalDateTime;

@Entity
@Table(name = "punto_acopio")
public class PuntoAcopio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // @OneToOne: relación uno a uno, porque en la BD "responsable_id" tiene UNIQUE
    // (un mismo usuario no puede ser responsable de dos puntos distintos)
    // fetch = LAZY: no cargar el objeto Usuario completo automáticamente,
    //         solo cuando el código realmente llame a getResponsable()
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "responsable_id", nullable = false, unique = true) // FK real en la tabla
    private Usuario responsable;

    // Igual que arriba: un punto tiene exactamente una ubicación, y esa ubicación
    // no se comparte con otro punto (también es UNIQUE en tu script)
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ubicacion_id", nullable = false, unique = true)
    private Ubicacion ubicacion;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Column(length = 20)
    private String telefono;

    @Column(length = 150)
    private String email;

    @Enumerated(EnumType.STRING) // Le dice a JPA que guarde/lea el ENUM como texto (ej. "ACTIVO"), no como número
    @JdbcTypeCode(SqlTypes.NAMED_ENUM) // Necesario porque en PostgreSQL "estado_punto" es un tipo ENUM nativo, no un VARCHAR normal
    @Column(nullable = false, columnDefinition = "estado_punto")
    private EstadoPunto estado;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_actualizacion", nullable = false)
    private LocalDateTime fechaActualizacion;

    public PuntoAcopio() {}

    // --- Getters y Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Usuario getResponsable() { return responsable; }
    public void setResponsable(Usuario responsable) { this.responsable = responsable; }

    public Ubicacion getUbicacion() { return ubicacion; }
    public void setUbicacion(Ubicacion ubicacion) { this.ubicacion = ubicacion; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public EstadoPunto getEstado() { return estado; }
    public void setEstado(EstadoPunto estado) { this.estado = estado; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public LocalDateTime getFechaActualizacion() { return fechaActualizacion; }
    public void setFechaActualizacion(LocalDateTime fechaActualizacion) { this.fechaActualizacion = fechaActualizacion; }
}
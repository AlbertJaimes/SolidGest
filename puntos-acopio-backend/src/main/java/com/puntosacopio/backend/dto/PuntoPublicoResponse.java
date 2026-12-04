package com.puntosacopio.backend.dto;

import java.math.BigDecimal;
import java.util.List;

// Representa exactamente lo que un ciudadano (sin login) puede ver de un punto.
// Nota que NO incluye el email/teléfono del responsable como persona,
// solo los datos de contacto del PUNTO en sí (que sí son públicos por diseño)
public class PuntoPublicoResponse {

    private Long id;
    private String nombre;
    private String descripcion;
    private String telefono;
    private String email;
    private String estado;

    // Datos de ubicación "aplanados" en el mismo DTO, en vez de anidar
    // un objeto Ubicacion completo — más simple de consumir desde el frontend
    private String direccion;
    private String municipio;
    private String departamento;
    private BigDecimal latitud;
    private BigDecimal longitud;

    // Lista de horarios también como DTOs simples (ver paso 2)
    private List<HorarioResponse> horarios;

    public PuntoPublicoResponse() {}

    // --- Getters y Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public String getMunicipio() { return municipio; }
    public void setMunicipio(String municipio) { this.municipio = municipio; }

    public String getDepartamento() { return departamento; }
    public void setDepartamento(String departamento) { this.departamento = departamento; }

    public BigDecimal getLatitud() { return latitud; }
    public void setLatitud(BigDecimal latitud) { this.latitud = latitud; }

    public BigDecimal getLongitud() { return longitud; }
    public void setLongitud(BigDecimal longitud) { this.longitud = longitud; }

    public List<HorarioResponse> getHorarios() { return horarios; }
    public void setHorarios(List<HorarioResponse> horarios) { this.horarios = horarios; }
}
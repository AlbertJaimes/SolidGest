package com.puntosacopio.backend.dto;

import java.math.BigDecimal;

// Lo que el responsable envía para crear su punto de acopio.
// Junta datos del punto Y de la ubicación en un solo request,
// para que el responsable no tenga que hacer dos llamadas separadas
public class CrearPuntoRequest {

    private String nombre;
    private String descripcion;
    private String telefono;
    private String email;

    private String direccion;
    private String municipio;
    private String departamento;
    private BigDecimal latitud;
    private BigDecimal longitud;

    public CrearPuntoRequest() {}

    // --- Getters y Setters ---
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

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
}
package com.puntosacopio.backend.dto;

// Lo que el responsable envía para proponer un suministro nuevo
public class SolicitudSuministroRequest {

    private String nombrePropuesto;
    private Long categoriaId; // Opcional: el responsable puede sugerir una categoría existente
    private String descripcion;

    public SolicitudSuministroRequest() {}

    public String getNombrePropuesto() { return nombrePropuesto; }
    public void setNombrePropuesto(String nombrePropuesto) { this.nombrePropuesto = nombrePropuesto; }

    public Long getCategoriaId() { return categoriaId; }
    public void setCategoriaId(Long categoriaId) { this.categoriaId = categoriaId; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
}
package com.puntosacopio.backend.dto;

public class SuministroRequest {
    private String nombre;
    private String descripcion;
    private Long categoriaId;
    private Long unidadBaseId;

    public SuministroRequest() {}

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public Long getCategoriaId() { return categoriaId; }
    public void setCategoriaId(Long categoriaId) { this.categoriaId = categoriaId; }

    public Long getUnidadBaseId() { return unidadBaseId; }
    public void setUnidadBaseId(Long unidadBaseId) { this.unidadBaseId = unidadBaseId; }
}
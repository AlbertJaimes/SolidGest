package com.puntosacopio.backend.dto;

import java.util.List;

// "Aplanamos" el nombre de categoría y unidad (en vez de anidar los objetos
// completos) para que el frontend consuma algo simple y directo,
// igual que hicimos con PuntoPublicoResponse en 6.1
public class SuministroResponse {
    private Long id;
    private String nombre;
    private String descripcion;
    private String categoriaNombre;
    private String unidadBaseNombre;
    private String unidadBaseAbreviatura;
    private Boolean activo;
    private List<PresentacionResponse> presentaciones;

    public SuministroResponse() {}

    // --- Getters y Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getCategoriaNombre() { return categoriaNombre; }
    public void setCategoriaNombre(String categoriaNombre) { this.categoriaNombre = categoriaNombre; }

    public String getUnidadBaseNombre() { return unidadBaseNombre; }
    public void setUnidadBaseNombre(String unidadBaseNombre) { this.unidadBaseNombre = unidadBaseNombre; }

    public String getUnidadBaseAbreviatura() { return unidadBaseAbreviatura; }
    public void setUnidadBaseAbreviatura(String unidadBaseAbreviatura) { this.unidadBaseAbreviatura = unidadBaseAbreviatura; }

    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }

    public List<PresentacionResponse> getPresentaciones() { return presentaciones; }
    public void setPresentaciones(List<PresentacionResponse> presentaciones) { this.presentaciones = presentaciones; }
}
package com.puntosacopio.backend.dto;

public class UnidadResponse {
    private Long id;
    private String nombre;
    private String abreviatura;
    private String tipo;
    private Boolean activo;

    public UnidadResponse() {}

    public UnidadResponse(Long id, String nombre, String abreviatura, String tipo, Boolean activo) {
        this.id = id;
        this.nombre = nombre;
        this.abreviatura = abreviatura;
        this.tipo = tipo;
        this.activo = activo;
    }

    // --- Getters y Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getAbreviatura() { return abreviatura; }
    public void setAbreviatura(String abreviatura) { this.abreviatura = abreviatura; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }
}
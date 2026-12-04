package com.puntosacopio.backend.dto;

public class UnidadRequest {
    private String nombre;
    private String abreviatura;
    private String tipo; // "CANTIDAD", "MASA", "VOLUMEN" o "LONGITUD"

    public UnidadRequest() {}

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getAbreviatura() { return abreviatura; }
    public void setAbreviatura(String abreviatura) { this.abreviatura = abreviatura; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
}
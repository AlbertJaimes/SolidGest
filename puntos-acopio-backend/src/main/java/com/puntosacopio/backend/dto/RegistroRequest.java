package com.puntosacopio.backend.dto;
//Lo que el visitante envía al solicitar registro como responsable.
//organizacionNombre es opcional: si el solicitante no representa
//ninguna organización, simplemente se deja vacío/null
public class RegistroRequest {

 private String nombre;
 private String apellido;
 private String email;
 private String password;
 private String telefono;

 // Campos opcionales de organización (solo si aplica)
 private String organizacionTipo;
 private String organizacionNombre;
 private String organizacionIdentificacion;

 public RegistroRequest() {}

 public String getNombre() { return nombre; }
 public void setNombre(String nombre) { this.nombre = nombre; }

 public String getApellido() { return apellido; }
 public void setApellido(String apellido) { this.apellido = apellido; }

 public String getEmail() { return email; }
 public void setEmail(String email) { this.email = email; }

 public String getPassword() { return password; }
 public void setPassword(String password) { this.password = password; }

 public String getTelefono() { return telefono; }
 public void setTelefono(String telefono) { this.telefono = telefono; }

 public String getOrganizacionTipo() { return organizacionTipo; }
 public void setOrganizacionTipo(String organizacionTipo) { this.organizacionTipo = organizacionTipo; }

 public String getOrganizacionNombre() { return organizacionNombre; }
 public void setOrganizacionNombre(String organizacionNombre) { this.organizacionNombre = organizacionNombre; }

 public String getOrganizacionIdentificacion() { return organizacionIdentificacion; }
 public void setOrganizacionIdentificacion(String organizacionIdentificacion) { this.organizacionIdentificacion = organizacionIdentificacion; }
}

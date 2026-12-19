package com.puntosacopio.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Lo que el visitante envía al solicitar registro como responsable.
// organizacionNombre es opcional: si el solicitante no representa
// ninguna organización, simplemente se deja vacío/null
public class RegistroRequest {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 80, message = "El nombre no puede superar 80 caracteres")
    private String nombre;

    @NotBlank(message = "El apellido es obligatorio")
    @Size(max = 80, message = "El apellido no puede superar 80 caracteres")
    private String apellido;

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "El correo no es válido")
    @Size(max = 150, message = "El correo no puede superar 150 caracteres")
    private String email;

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 8, message = "La contraseña debe tener al menos 8 caracteres")
    private String password;

    @NotBlank(message = "El teléfono es obligatorio")
    @Size(max = 20, message = "El teléfono no puede superar 20 caracteres")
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

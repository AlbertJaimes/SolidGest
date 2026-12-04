package com.puntosacopio.backend.dto;

//DTO = Data Transfer Object. Representa exactamente lo que el cliente
//(frontend) envía al hacer login. NO reutilizamos la entidad Usuario
//directamente aquí, porque el login solo necesita email y password,
//no los 10 campos completos de la tabla usuario
public class LoginRequest {

 private String email;
 private String password;

 public LoginRequest() {}

 public String getEmail() { return email; }
 public void setEmail(String email) { this.email = email; }

 public String getPassword() { return password; }
 public void setPassword(String password) { this.password = password; }
}
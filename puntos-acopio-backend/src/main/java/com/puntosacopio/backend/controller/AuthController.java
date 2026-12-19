package com.puntosacopio.backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.puntosacopio.backend.dto.LoginRequest;
import com.puntosacopio.backend.dto.LoginResponse;
import com.puntosacopio.backend.dto.RegistroRequest;
import com.puntosacopio.backend.service.AuthService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // POST http://localhost:8080/api/auth/login
    // @RequestBody: le dice a Spring que convierta el JSON recibido
    // automáticamente en un objeto LoginRequest
    @PostMapping("/auth/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return ResponseEntity.ok(response); // 200 OK + el token en el body
    }

    // POST http://localhost:8080/api/registro
    @PostMapping("/registro")
    public ResponseEntity<String> registro(@Valid @RequestBody RegistroRequest request) {
        authService.registrar(request);
        // 201 CREATED: el estándar HTTP correcto para "se creó un recurso nuevo"
        return ResponseEntity.status(HttpStatus.CREATED)
                .body("Solicitud de registro enviada. Espera la aprobación del administrador.");
    }
}
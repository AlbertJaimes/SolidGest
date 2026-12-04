package com.puntosacopio.backend.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

// @RestControllerAdvice: le dice a Spring que esta clase intercepta
// excepciones lanzadas por CUALQUIER @RestController de la aplicación,
// antes de que lleguen a convertirse en el forward interno hacia /error
// que nos estaba causando el problema del 403
@RestControllerAdvice
public class GlobalExceptionHandler {

    // Capturamos específicamente RuntimeException, que es lo que lanzamos
    // "a mano" en AuthService (credenciales inválidas, cuenta pendiente, etc.)
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>> manejarRuntimeException(RuntimeException ex) {

        // Armamos un cuerpo de respuesta JSON consistente y claro,
        // en vez de la página de error genérica de Spring
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.UNAUTHORIZED.value()); // 401: el estándar correcto
                                                                // para "credenciales inválidas"
                                                                // o "cuenta no habilitada"
        body.put("mensaje", ex.getMessage());

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(body);
    }
}
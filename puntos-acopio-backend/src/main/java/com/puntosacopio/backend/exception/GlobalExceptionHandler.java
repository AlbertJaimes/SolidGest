package com.puntosacopio.backend.exception;

import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.puntosacopio.backend.util.FechaHora;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<Map<String, Object>> manejarApiException(ApiException ex) {
        return respuesta(ex.getStatus(), ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> manejarValidacion(MethodArgumentNotValidException ex) {
        String mensaje = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getDefaultMessage())
                .collect(Collectors.joining(". "));
        if (mensaje.isBlank()) {
            mensaje = "Revisa los datos enviados";
        }
        return respuesta(HttpStatus.BAD_REQUEST, mensaje);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> manejarJsonInvalido(HttpMessageNotReadableException ex) {
        return respuesta(HttpStatus.BAD_REQUEST, "El cuerpo de la petición no es válido");
    }

    @ExceptionHandler({DataIntegrityViolationException.class, DataAccessException.class})
    public ResponseEntity<Map<String, Object>> manejarBaseDeDatos(DataAccessException ex) {
        return respuesta(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo completar la operación");
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>> manejarRuntimeException(RuntimeException ex) {
        if (esErrorInterno(ex)) {
            return respuesta(HttpStatus.INTERNAL_SERVER_ERROR, "Ocurrió un error interno");
        }

        String mensaje = ex.getMessage() == null ? "No se pudo completar la operación" : ex.getMessage();
        return respuesta(clasificar(mensaje), mensaje);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> manejarExcepcion(Exception ex) {
        return respuesta(HttpStatus.INTERNAL_SERVER_ERROR, "Ocurrió un error interno");
    }

    private HttpStatus clasificar(String mensaje) {
        String texto = mensaje.toLowerCase();
        if (texto.contains("credenciales inválidas")) {
            return HttpStatus.UNAUTHORIZED;
        }
        if (texto.contains("pendiente de aprobación") || texto.contains("suspendida")
                || texto.contains("no tienes permiso")) {
            return HttpStatus.FORBIDDEN;
        }
        if (texto.contains("no encontrad") || texto.contains("no está disponible")
                || texto.contains("aún no has registrado")) {
            return HttpStatus.NOT_FOUND;
        }
        if (texto.contains("ya existe") || texto.contains("ya fue procesada")
                || texto.contains("ya tienes un punto")) {
            return HttpStatus.CONFLICT;
        }
        return HttpStatus.BAD_REQUEST;
    }

    private boolean esErrorInterno(RuntimeException ex) {
        if (ex instanceof DataAccessException) {
            return true;
        }
        String mensaje = ex.getMessage();
        if (mensaje == null) {
            return true;
        }
        String texto = mensaje.toLowerCase();
        return texto.contains("could not execute")
                || texto.contains("sql [")
                || texto.contains("constraint")
                || texto.contains("jdbc")
                || texto.contains("hibernate");
    }

    private ResponseEntity<Map<String, Object>> respuesta(HttpStatus status, String mensaje) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", FechaHora.ahoraUtc().atOffset(ZoneOffset.UTC)
                .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME));
        body.put("status", status.value());
        body.put("mensaje", mensaje);
        return ResponseEntity.status(status).body(body);
    }
}

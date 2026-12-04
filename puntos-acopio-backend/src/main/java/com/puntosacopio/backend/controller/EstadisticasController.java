package com.puntosacopio.backend.controller;

import com.puntosacopio.backend.dto.EstadisticasResponse;
import com.puntosacopio.backend.service.EstadisticasService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Ruta: src/main/java/com/puntosacopio/backend/controller/EstadisticasController.java
// GET /api/admin/estadisticas
// No hace falta tocar SecurityConfig: la regla existente
// "/api/admin/**" -> hasRole("ADMINISTRADOR") ya protege esta ruta.
@RestController
@RequestMapping("/api/admin/estadisticas")
public class EstadisticasController {

    private final EstadisticasService estadisticasService;

    public EstadisticasController(EstadisticasService estadisticasService) {
        this.estadisticasService = estadisticasService;
    }

    @GetMapping
    public EstadisticasResponse obtener() {
        return estadisticasService.obtener();
    }
}

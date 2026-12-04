package com.puntosacopio.backend.controller;

import com.puntosacopio.backend.dto.NecesidadResponse;
import com.puntosacopio.backend.service.NecesidadService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Este controller expone la ruta pública, anidada bajo /api/puntos
// (ya cubierta por la regla .requestMatchers("/api/puntos/**").permitAll())
@RestController
@RequestMapping("/api/puntos")
public class NecesidadPublicaController {

    private final NecesidadService necesidadService;

    public NecesidadPublicaController(NecesidadService necesidadService) {
        this.necesidadService = necesidadService;
    }

    // GET http://localhost:8080/api/puntos/1/necesidades — PÚBLICO
    @GetMapping("/{puntoId}/necesidades")
    public List<NecesidadResponse> listarActivas(@PathVariable Long puntoId) {
        return necesidadService.listarNecesidadesActivasDePunto(puntoId);
    }
} 	
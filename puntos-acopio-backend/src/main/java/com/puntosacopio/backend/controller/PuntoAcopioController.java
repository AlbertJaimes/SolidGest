package com.puntosacopio.backend.controller;

import com.puntosacopio.backend.dto.PuntoPublicoResponse;
import com.puntosacopio.backend.service.PuntoAcopioService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/puntos")
public class PuntoAcopioController {

    private final PuntoAcopioService puntoAcopioService;

    public PuntoAcopioController(PuntoAcopioService puntoAcopioService) {
        this.puntoAcopioService = puntoAcopioService;
    }

    // GET http://localhost:8080/api/puntos
    @GetMapping
    public List<PuntoPublicoResponse> listarPuntos() {
        return puntoAcopioService.listarPuntosPublicos();
    }

    // GET http://localhost:8080/api/puntos/1
    @GetMapping("/{id}")
    public PuntoPublicoResponse obtenerPunto(@PathVariable Long id) {
        return puntoAcopioService.obtenerPuntoPublico(id);
    }
}
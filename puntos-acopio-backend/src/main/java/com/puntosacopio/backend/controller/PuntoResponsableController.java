package com.puntosacopio.backend.controller;

import com.puntosacopio.backend.config.UsuarioPrincipal;
import com.puntosacopio.backend.dto.ActualizarPuntoRequest;
import com.puntosacopio.backend.dto.CrearPuntoRequest;
import com.puntosacopio.backend.dto.PuntoPublicoResponse;
import com.puntosacopio.backend.service.PuntoAcopioService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/responsable/punto")
public class PuntoResponsableController {

    private final PuntoAcopioService puntoAcopioService;

    public PuntoResponsableController(PuntoAcopioService puntoAcopioService) {
        this.puntoAcopioService = puntoAcopioService;
    }

    // POST http://localhost:8080/api/responsable/punto
    @PostMapping
    public PuntoPublicoResponse crear(@RequestBody CrearPuntoRequest request,
                                       @AuthenticationPrincipal UsuarioPrincipal principal) {
        return puntoAcopioService.crearPunto(principal.getUsuario().getId(), request);
    }

    // GET http://localhost:8080/api/responsable/punto
    @GetMapping
    public PuntoPublicoResponse obtenerMio(@AuthenticationPrincipal UsuarioPrincipal principal) {
        return puntoAcopioService.obtenerMiPunto(principal.getUsuario().getId());
    }

    // PUT http://localhost:8080/api/responsable/punto
    @PutMapping
    public PuntoPublicoResponse actualizar(@RequestBody ActualizarPuntoRequest request,
                                            @AuthenticationPrincipal UsuarioPrincipal principal) {
        return puntoAcopioService.actualizarMiPunto(principal.getUsuario().getId(), request);
    }
}
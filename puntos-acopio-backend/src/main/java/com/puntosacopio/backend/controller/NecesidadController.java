package com.puntosacopio.backend.controller;

import com.puntosacopio.backend.config.UsuarioPrincipal;
import com.puntosacopio.backend.dto.NecesidadRequest;
import com.puntosacopio.backend.dto.NecesidadResponse;
import com.puntosacopio.backend.service.NecesidadService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/responsable/necesidades")
public class NecesidadController {

    private final NecesidadService necesidadService;

    public NecesidadController(NecesidadService necesidadService) {
        this.necesidadService = necesidadService;
    }

    // GET http://localhost:8080/api/responsable/necesidades
    @GetMapping
    public List<NecesidadResponse> listarMias(@AuthenticationPrincipal UsuarioPrincipal principal) {
        return necesidadService.listarMisNecesidades(principal.getUsuario().getId());
    }

    // POST http://localhost:8080/api/responsable/necesidades
    @PostMapping
    public NecesidadResponse crear(@RequestBody NecesidadRequest request,
                                    @AuthenticationPrincipal UsuarioPrincipal principal) {
        return necesidadService.crear(principal.getUsuario().getId(), request);
    }

    // PUT http://localhost:8080/api/responsable/necesidades/1
    @PutMapping("/{id}")
    public NecesidadResponse actualizar(@PathVariable Long id,
                                         @RequestBody NecesidadRequest request,
                                         @AuthenticationPrincipal UsuarioPrincipal principal) {
        return necesidadService.actualizar(principal.getUsuario().getId(), id, request);
    }

    // PUT http://localhost:8080/api/responsable/necesidades/1/cubrir
    @PutMapping("/{id}/cubrir")
    public String marcarCubierta(@PathVariable Long id, @AuthenticationPrincipal UsuarioPrincipal principal) {
        necesidadService.marcarCubierta(principal.getUsuario().getId(), id);
        return "Necesidad marcada como cubierta";
    }

    // PUT http://localhost:8080/api/responsable/necesidades/1/cancelar
    @PutMapping("/{id}/cancelar")
    public String cancelar(@PathVariable Long id, @AuthenticationPrincipal UsuarioPrincipal principal) {
        necesidadService.cancelar(principal.getUsuario().getId(), id);
        return "Necesidad cancelada";
    }
}
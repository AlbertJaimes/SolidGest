package com.puntosacopio.backend.controller;

import com.puntosacopio.backend.config.UsuarioPrincipal;
import com.puntosacopio.backend.dto.SolicitudSuministroRequest;
import com.puntosacopio.backend.dto.SolicitudSuministroResponse;
import com.puntosacopio.backend.service.SolicitudSuministroService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/responsable/solicitudes-suministro")
public class SolicitudSuministroResponsableController {

    private final SolicitudSuministroService solicitudService;

    public SolicitudSuministroResponsableController(SolicitudSuministroService solicitudService) {
        this.solicitudService = solicitudService;
    }

    // POST http://localhost:8080/api/responsable/solicitudes-suministro
    @PostMapping
    public SolicitudSuministroResponse crear(@RequestBody SolicitudSuministroRequest request,
                                              @AuthenticationPrincipal UsuarioPrincipal principal) {
        return solicitudService.crear(principal.getUsuario().getId(), request);
    }

    // GET http://localhost:8080/api/responsable/solicitudes-suministro
    @GetMapping
    public List<SolicitudSuministroResponse> listarMias(@AuthenticationPrincipal UsuarioPrincipal principal) {
        return solicitudService.listarMias(principal.getUsuario().getId());
    }
}
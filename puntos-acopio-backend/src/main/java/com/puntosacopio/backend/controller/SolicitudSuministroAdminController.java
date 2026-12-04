package com.puntosacopio.backend.controller;

import com.puntosacopio.backend.config.UsuarioPrincipal;
import com.puntosacopio.backend.dto.AprobarSolicitudSuministroRequest;
import com.puntosacopio.backend.dto.RespuestaSolicitudRequest;
import com.puntosacopio.backend.dto.SolicitudSuministroResponse;
import com.puntosacopio.backend.service.SolicitudSuministroService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/solicitudes-suministro")
public class SolicitudSuministroAdminController {

    private final SolicitudSuministroService solicitudService;

    public SolicitudSuministroAdminController(SolicitudSuministroService solicitudService) {
        this.solicitudService = solicitudService;
    }

    // GET http://localhost:8080/api/admin/solicitudes-suministro
    @GetMapping
    public List<SolicitudSuministroResponse> listarPendientes() {
        return solicitudService.listarPendientes();
    }

    // PUT http://localhost:8080/api/admin/solicitudes-suministro/1/aprobar
    @PutMapping("/{id}/aprobar")
    public SolicitudSuministroResponse aprobar(@PathVariable Long id,
                                                @RequestBody AprobarSolicitudSuministroRequest request,
                                                @AuthenticationPrincipal UsuarioPrincipal principal) {
        return solicitudService.aprobar(id, principal.getUsuario().getId(), request);
    }

    // PUT http://localhost:8080/api/admin/solicitudes-suministro/1/rechazar
    @PutMapping("/{id}/rechazar")
    public SolicitudSuministroResponse rechazar(@PathVariable Long id,
                                                 @RequestBody RespuestaSolicitudRequest request,
                                                 @AuthenticationPrincipal UsuarioPrincipal principal) {
        return solicitudService.rechazar(id, principal.getUsuario().getId(), request.getObservacionAdmin());
    }
}
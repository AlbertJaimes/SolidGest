package com.puntosacopio.backend.controller;

import com.puntosacopio.backend.config.UsuarioPrincipal;
import com.puntosacopio.backend.dto.RespuestaSolicitudRequest;
import com.puntosacopio.backend.entity.SolicitudRegistro;
import com.puntosacopio.backend.service.SolicitudRegistroService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/solicitudes-registro")
public class SolicitudRegistroController {

    private final SolicitudRegistroService solicitudRegistroService;

    public SolicitudRegistroController(SolicitudRegistroService solicitudRegistroService) {
        this.solicitudRegistroService = solicitudRegistroService;
    }

    // GET http://localhost:8080/api/admin/solicitudes-registro
    @GetMapping
    public List<SolicitudRegistro> listarPendientes() {
        return solicitudRegistroService.listarPendientes();
    }

    // PUT http://localhost:8080/api/admin/solicitudes-registro/1/aprobar
    // @AuthenticationPrincipal: Spring Security inyecta aquí directamente
    // el UsuarioPrincipal del administrador que está haciendo la petición
    // (extraído automáticamente del token JWT ya validado por el JwtFilter),
    // así no tenemos que pedirle al frontend que nos mande su propio id
    @PutMapping("/{id}/aprobar")
    public String aprobar(@PathVariable Long id, @AuthenticationPrincipal UsuarioPrincipal principal) {
        Long administradorId = principal.getUsuario().getId();
        solicitudRegistroService.aprobar(id, administradorId);
        return "Solicitud aprobada correctamente";
    }

    // PUT http://localhost:8080/api/admin/solicitudes-registro/1/rechazar
    @PutMapping("/{id}/rechazar")
    public String rechazar(@PathVariable Long id,
                            @RequestBody RespuestaSolicitudRequest request,
                            @AuthenticationPrincipal UsuarioPrincipal principal) {
        Long administradorId = principal.getUsuario().getId();
        solicitudRegistroService.rechazar(id, administradorId, request.getObservacionAdmin());
        return "Solicitud rechazada correctamente";
    }
}
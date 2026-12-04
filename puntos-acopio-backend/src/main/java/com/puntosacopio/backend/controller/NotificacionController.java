package com.puntosacopio.backend.controller;

import com.puntosacopio.backend.config.UsuarioPrincipal;
import com.puntosacopio.backend.dto.NotificacionResponse;
import com.puntosacopio.backend.service.NotificacionService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Nota: esta ruta NO empieza con /api/admin ni /api/responsable, porque
// AMBOS roles necesitan ver sus propias notificaciones. Por eso queda
// cubierta por la regla genérica .anyRequest().authenticated() de tu
// SecurityConfig — cualquier usuario logueado puede acceder, pero cada
// quien solo ve LAS SUYAS (eso lo garantiza el service, filtrando por
// el id del usuario autenticado)
@RestController
@RequestMapping("/api/notificaciones")
public class NotificacionController {

    private final NotificacionService notificacionService;

    public NotificacionController(NotificacionService notificacionService) {
        this.notificacionService = notificacionService;
    }

    // GET http://localhost:8080/api/notificaciones
    @GetMapping
    public List<NotificacionResponse> listarMias(@AuthenticationPrincipal UsuarioPrincipal principal) {
        return notificacionService.listarMias(principal.getUsuario().getId());
    }

    // PUT http://localhost:8080/api/notificaciones/1/leer
    @PutMapping("/{id}/leer")
    public String marcarLeida(@PathVariable Long id, @AuthenticationPrincipal UsuarioPrincipal principal) {
        notificacionService.marcarLeida(principal.getUsuario().getId(), id);
        return "Notificación marcada como leída";
    }
}
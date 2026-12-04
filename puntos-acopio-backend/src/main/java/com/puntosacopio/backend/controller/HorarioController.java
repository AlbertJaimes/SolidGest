package com.puntosacopio.backend.controller;

import com.puntosacopio.backend.config.UsuarioPrincipal;
import com.puntosacopio.backend.dto.HorarioRequest;
import com.puntosacopio.backend.dto.HorarioResponse;
import com.puntosacopio.backend.service.HorarioService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/responsable/punto/horarios")
public class HorarioController {

    private final HorarioService horarioService;

    public HorarioController(HorarioService horarioService) {
        this.horarioService = horarioService;
    }

    // GET http://localhost:8080/api/responsable/punto/horarios
    @GetMapping
    public List<HorarioResponse> listarMios(@AuthenticationPrincipal UsuarioPrincipal principal) {
        return horarioService.listarMisHorarios(principal.getUsuario().getId());
    }

    // POST http://localhost:8080/api/responsable/punto/horarios
    // Este mismo endpoint sirve tanto para CREAR como para ACTUALIZAR
    // (el service decide internamente cuál de las dos operaciones hacer)
    @PostMapping
    public HorarioResponse guardar(@RequestBody HorarioRequest request,
                                    @AuthenticationPrincipal UsuarioPrincipal principal) {
        return horarioService.guardarHorario(principal.getUsuario().getId(), request);
    }

    // DELETE http://localhost:8080/api/responsable/punto/horarios/1
    @DeleteMapping("/{id}")
    public String eliminar(@PathVariable Long id, @AuthenticationPrincipal UsuarioPrincipal principal) {
        horarioService.eliminarHorario(principal.getUsuario().getId(), id);
        return "Horario eliminado correctamente";
    }
}
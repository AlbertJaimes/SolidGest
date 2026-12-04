package com.puntosacopio.backend.controller;

import com.puntosacopio.backend.config.UsuarioPrincipal;
import com.puntosacopio.backend.dto.InventarioResponse;
import com.puntosacopio.backend.dto.MovimientoRequest;
import com.puntosacopio.backend.dto.MovimientoResponse;
import com.puntosacopio.backend.service.InventarioService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/responsable/inventario")
public class InventarioController {

    private final InventarioService inventarioService;

    public InventarioController(InventarioService inventarioService) {
        this.inventarioService = inventarioService;
    }

    // GET http://localhost:8080/api/responsable/inventario
    @GetMapping
    public List<InventarioResponse> listarMio(@AuthenticationPrincipal UsuarioPrincipal principal) {
        return inventarioService.listarMiInventario(principal.getUsuario().getId());
    }

    // POST http://localhost:8080/api/responsable/inventario/movimientos
    @PostMapping("/movimientos")
    public InventarioResponse registrarMovimiento(@RequestBody MovimientoRequest request,
                                                     @AuthenticationPrincipal UsuarioPrincipal principal) {
        return inventarioService.registrarMovimiento(principal.getUsuario().getId(), request);
    }

    // GET http://localhost:8080/api/responsable/inventario/movimientos
    @GetMapping("/movimientos")
    public List<MovimientoResponse> listarMisMovimientos(@AuthenticationPrincipal UsuarioPrincipal principal) {
        return inventarioService.listarMisMovimientos(principal.getUsuario().getId());
    }
}
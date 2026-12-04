package com.puntosacopio.backend.controller;

import com.puntosacopio.backend.dto.UnidadRequest;
import com.puntosacopio.backend.dto.UnidadResponse;
import com.puntosacopio.backend.service.UnidadMedidaService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class UnidadMedidaController {

    private final UnidadMedidaService unidadService;

    public UnidadMedidaController(UnidadMedidaService unidadService) {
        this.unidadService = unidadService;
    }

    // GET http://localhost:8080/api/catalogo/unidades — PÚBLICO
    @GetMapping("/api/catalogo/unidades")
    public List<UnidadResponse> listarPublicas() {
        return unidadService.listarActivas();
    }

    @GetMapping("/api/admin/catalogo/unidades")
    public List<UnidadResponse> listarTodas() {
        return unidadService.listarTodas();
    }

    @PostMapping("/api/admin/catalogo/unidades")
    public UnidadResponse crear(@RequestBody UnidadRequest request) {
        return unidadService.crear(request);
    }

    @PutMapping("/api/admin/catalogo/unidades/{id}/desactivar")
    public String desactivar(@PathVariable Long id) {
        unidadService.desactivar(id);
        return "Unidad desactivada correctamente";
    }

    @PutMapping("/api/admin/catalogo/unidades/{id}/reactivar")
    public String reactivar(@PathVariable Long id) {
        unidadService.reactivar(id);
        return "Unidad reactivada correctamente";
    }
}
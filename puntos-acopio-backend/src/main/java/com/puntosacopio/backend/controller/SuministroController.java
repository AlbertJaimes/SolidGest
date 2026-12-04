package com.puntosacopio.backend.controller;

import com.puntosacopio.backend.dto.SuministroRequest;
import com.puntosacopio.backend.dto.SuministroResponse;
import com.puntosacopio.backend.service.SuministroService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class SuministroController {

    private final SuministroService suministroService;

    public SuministroController(SuministroService suministroService) {
        this.suministroService = suministroService;
    }

    // GET http://localhost:8080/api/catalogo/suministros — PÚBLICO
    @GetMapping("/api/catalogo/suministros")
    public List<SuministroResponse> listarPublicos() {
        return suministroService.listarActivos();
    }

    @GetMapping("/api/admin/catalogo/suministros")
    public List<SuministroResponse> listarTodos() {
        return suministroService.listarTodos();
    }

    @PostMapping("/api/admin/catalogo/suministros")
    public SuministroResponse crear(@RequestBody SuministroRequest request) {
        return suministroService.crear(request);
    }

    @PutMapping("/api/admin/catalogo/suministros/{id}/desactivar")
    public String desactivar(@PathVariable Long id) {
        suministroService.desactivar(id);
        return "Suministro desactivado correctamente";
    }

    @PutMapping("/api/admin/catalogo/suministros/{id}/reactivar")
    public String reactivar(@PathVariable Long id) {
        suministroService.reactivar(id);
        return "Suministro reactivado correctamente";
    }
}
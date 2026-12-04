package com.puntosacopio.backend.controller;

import com.puntosacopio.backend.dto.CategoriaRequest;
import com.puntosacopio.backend.dto.CategoriaResponse;
import com.puntosacopio.backend.service.CategoriaSuministroService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class CategoriaSuministroController {

    private final CategoriaSuministroService categoriaService;

    public CategoriaSuministroController(CategoriaSuministroService categoriaService) {
        this.categoriaService = categoriaService;
    }

    // GET http://localhost:8080/api/catalogo/categorias — PÚBLICO
    @GetMapping("/api/catalogo/categorias")
    public List<CategoriaResponse> listarPublicas() {
        return categoriaService.listarActivas();
    }

    // A partir de aquí, todo bajo /api/admin/catalogo/categorias — SOLO ADMINISTRADOR

    @GetMapping("/api/admin/catalogo/categorias")
    public List<CategoriaResponse> listarTodas() {
        return categoriaService.listarTodas();
    }

    @PostMapping("/api/admin/catalogo/categorias")
    public CategoriaResponse crear(@RequestBody CategoriaRequest request) {
        return categoriaService.crear(request);
    }

    @PutMapping("/api/admin/catalogo/categorias/{id}")
    public CategoriaResponse actualizar(@PathVariable Long id, @RequestBody CategoriaRequest request) {
        return categoriaService.actualizar(id, request);
    }

    @PutMapping("/api/admin/catalogo/categorias/{id}/desactivar")
    public String desactivar(@PathVariable Long id) {
        categoriaService.desactivar(id);
        return "Categoría desactivada correctamente";
    }

    @PutMapping("/api/admin/catalogo/categorias/{id}/reactivar")
    public String reactivar(@PathVariable Long id) {
        categoriaService.reactivar(id);
        return "Categoría reactivada correctamente";
    }
}
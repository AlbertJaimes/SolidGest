package com.puntosacopio.backend.controller;

import com.puntosacopio.backend.dto.PresentacionRequest;
import com.puntosacopio.backend.dto.PresentacionResponse;
import com.puntosacopio.backend.service.PresentacionSuministroService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/catalogo/presentaciones")
public class PresentacionSuministroController {

    private final PresentacionSuministroService presentacionService;

    public PresentacionSuministroController(PresentacionSuministroService presentacionService) {
        this.presentacionService = presentacionService;
    }

    // POST http://localhost:8080/api/admin/catalogo/presentaciones
    @PostMapping
    public PresentacionResponse crear(@RequestBody PresentacionRequest request) {
        return presentacionService.crear(request);
    }

    @PutMapping("/{id}/desactivar")
    public String desactivar(@PathVariable Long id) {
        presentacionService.desactivar(id);
        return "Presentación desactivada correctamente";
    }

    @PutMapping("/{id}/reactivar")
    public String reactivar(@PathVariable Long id) {
        presentacionService.reactivar(id);
        return "Presentación reactivada correctamente";
    }
}
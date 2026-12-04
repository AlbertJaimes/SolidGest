package com.puntosacopio.backend.controller;

import com.puntosacopio.backend.config.UsuarioPrincipal;
import com.puntosacopio.backend.service.PdfService;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/responsable/informes")
public class InformeController {

    private final PdfService pdfService;

    public InformeController(PdfService pdfService) {
        this.pdfService = pdfService;
    }

    // GET http://localhost:8080/api/responsable/informes/inventario
    @GetMapping("/inventario")
    public ResponseEntity<byte[]> descargarInformeInventario(@AuthenticationPrincipal UsuarioPrincipal principal) {
        byte[] pdf = pdfService.generarInformeInventario(principal.getUsuario().getId());
        return construirRespuestaPdf(pdf, "informe_inventario.pdf");
    }

    // GET http://localhost:8080/api/responsable/informes/necesidades
    @GetMapping("/necesidades")
    public ResponseEntity<byte[]> descargarInformeNecesidades(@AuthenticationPrincipal UsuarioPrincipal principal) {
        byte[] pdf = pdfService.generarInformeNecesidades(principal.getUsuario().getId());
        return construirRespuestaPdf(pdf, "informe_necesidades.pdf");
    }

    // Método reutilizado por ambos endpoints: arma la respuesta HTTP con
    // los headers correctos para que el navegador/Postman lo reconozca
    // como un archivo PDF descargable
    private ResponseEntity<byte[]> construirRespuestaPdf(byte[] pdf, String nombreArchivo) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        // ContentDisposition "attachment": le dice al navegador que debe
        // descargarlo con ese nombre, en vez de intentar mostrarlo inline
        headers.setContentDisposition(
                ContentDisposition.attachment().filename(nombreArchivo).build());

        return ResponseEntity.ok()
                .headers(headers)
                .body(pdf);
    }
}
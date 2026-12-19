package com.puntosacopio.backend.service;

import com.puntosacopio.backend.dto.PresentacionRequest;
import com.puntosacopio.backend.dto.PresentacionResponse;
import com.puntosacopio.backend.entity.PresentacionSuministro;
import com.puntosacopio.backend.entity.Suministro;
import com.puntosacopio.backend.entity.UnidadMedida;
import com.puntosacopio.backend.repository.PresentacionSuministroRepository;
import com.puntosacopio.backend.repository.SuministroRepository;
import com.puntosacopio.backend.repository.UnidadMedidaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import com.puntosacopio.backend.util.FechaHora;

@Service
public class PresentacionSuministroService {

    private final PresentacionSuministroRepository presentacionRepository;
    private final SuministroRepository suministroRepository;
    private final UnidadMedidaRepository unidadRepository;

    public PresentacionSuministroService(PresentacionSuministroRepository presentacionRepository,
                                          SuministroRepository suministroRepository,
                                          UnidadMedidaRepository unidadRepository) {
        this.presentacionRepository = presentacionRepository;
        this.suministroRepository = suministroRepository;
        this.unidadRepository = unidadRepository;
    }

    @Transactional
    public PresentacionResponse crear(PresentacionRequest request) {
        Suministro suministro = suministroRepository.findById(request.getSuministroId())
                .orElseThrow(() -> new RuntimeException("Suministro no encontrado"));

        UnidadMedida unidad = unidadRepository.findById(request.getUnidadId())
                .orElseThrow(() -> new RuntimeException("Unidad de medida no encontrada"));

        // Validamos el UNIQUE(suministro_id, nombre) de tu script SQL,
        // dando un mensaje claro antes de que falle en la base de datos
        boolean existe = presentacionRepository.findAll().stream()
                .anyMatch(p -> p.getSuministro().getId().equals(suministro.getId())
                        && p.getNombre().equalsIgnoreCase(request.getNombre()));
        if (existe) {
            throw new RuntimeException("Ya existe una presentación con ese nombre para este suministro");
        }

        PresentacionSuministro presentacion = new PresentacionSuministro();
        presentacion.setSuministro(suministro);
        presentacion.setNombre(request.getNombre());
        presentacion.setCantidad(request.getCantidad());
        presentacion.setUnidad(unidad);
        // Si no envían factor_conversion, usamos 1 por defecto
        // (igual que el DEFAULT de la columna en PostgreSQL)
        presentacion.setFactorConversion(
                request.getFactorConversion() != null ? request.getFactorConversion() : BigDecimal.ONE
        );
        presentacion.setActivo(true);
        presentacion.setFechaCreacion(FechaHora.ahoraUtc());
        presentacion = presentacionRepository.save(presentacion);

        return convertirADTO(presentacion);
    }

    @Transactional
    public void desactivar(Long id) {
        PresentacionSuministro presentacion = presentacionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Presentación no encontrada"));
        presentacion.setActivo(false);
        presentacionRepository.save(presentacion);
    }

    @Transactional
    public void reactivar(Long id) {
        PresentacionSuministro presentacion = presentacionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Presentación no encontrada"));
        presentacion.setActivo(true);
        presentacionRepository.save(presentacion);
    }

    private PresentacionResponse convertirADTO(PresentacionSuministro p) {
        return new PresentacionResponse(
                p.getId(),
                p.getNombre(),
                p.getCantidad(),
                p.getUnidad().getAbreviatura(),
                p.getFactorConversion(),
                p.getActivo()
        );
    }
}
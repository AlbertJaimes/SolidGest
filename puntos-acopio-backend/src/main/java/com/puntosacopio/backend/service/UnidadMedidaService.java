package com.puntosacopio.backend.service;

import com.puntosacopio.backend.dto.UnidadRequest;
import com.puntosacopio.backend.dto.UnidadResponse;
import com.puntosacopio.backend.entity.TipoUnidad;
import com.puntosacopio.backend.entity.UnidadMedida;
import com.puntosacopio.backend.repository.UnidadMedidaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.puntosacopio.backend.util.FechaHora;
import java.util.List;

@Service
public class UnidadMedidaService {

    private final UnidadMedidaRepository unidadRepository;

    public UnidadMedidaService(UnidadMedidaRepository unidadRepository) {
        this.unidadRepository = unidadRepository;
    }

    @Transactional(readOnly = true)
    public List<UnidadResponse> listarActivas() {
        return unidadRepository.findAll().stream()
                .filter(UnidadMedida::getActivo)
                .map(this::convertirADTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<UnidadResponse> listarTodas() {
        return unidadRepository.findAll().stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Transactional
    public UnidadResponse crear(UnidadRequest request) {
        boolean existeNombre = unidadRepository.findAll().stream()
                .anyMatch(u -> u.getNombre().equalsIgnoreCase(request.getNombre()));
        if (existeNombre) {
            throw new RuntimeException("Ya existe una unidad con ese nombre");
        }

        boolean existeAbreviatura = unidadRepository.findAll().stream()
                .anyMatch(u -> u.getAbreviatura().equalsIgnoreCase(request.getAbreviatura()));
        if (existeAbreviatura) {
            throw new RuntimeException("Ya existe una unidad con esa abreviatura");
        }

        TipoUnidad tipo;
        try {
            tipo = TipoUnidad.valueOf(request.getTipo().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Tipo de unidad inválido: " + request.getTipo());
        }

        UnidadMedida unidad = new UnidadMedida();
        unidad.setNombre(request.getNombre());
        unidad.setAbreviatura(request.getAbreviatura());
        unidad.setTipo(tipo);
        unidad.setActivo(true);
        unidad.setFechaCreacion(FechaHora.ahoraUtc());
        unidad = unidadRepository.save(unidad);

        return convertirADTO(unidad);
    }

    @Transactional
    public void desactivar(Long id) {
        UnidadMedida unidad = unidadRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Unidad no encontrada"));
        unidad.setActivo(false);
        unidadRepository.save(unidad);
    }

    @Transactional
    public void reactivar(Long id) {
        UnidadMedida unidad = unidadRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Unidad no encontrada"));
        unidad.setActivo(true);
        unidadRepository.save(unidad);
    }

    private UnidadResponse convertirADTO(UnidadMedida u) {
        return new UnidadResponse(u.getId(), u.getNombre(), u.getAbreviatura(), u.getTipo().name(), u.getActivo());
    }
}
package com.puntosacopio.backend.service;

import com.puntosacopio.backend.dto.CategoriaRequest;
import com.puntosacopio.backend.dto.CategoriaResponse;
import com.puntosacopio.backend.entity.CategoriaSuministro;
import com.puntosacopio.backend.repository.CategoriaSuministroRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.puntosacopio.backend.util.FechaHora;
import java.util.List;

@Service
public class CategoriaSuministroService {

    private final CategoriaSuministroRepository categoriaRepository;

    public CategoriaSuministroService(CategoriaSuministroRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    // Pública/compartida: cualquiera puede consultar las categorías activas
    // (las necesita tanto el ciudadano al ver necesidades, como el responsable
    // al proponer un nuevo suministro)
    @Transactional(readOnly = true)
    public List<CategoriaResponse> listarActivas() {
        return categoriaRepository.findAll().stream()
                .filter(CategoriaSuministro::getActivo)
                .map(this::convertirADTO)
                .toList();
    }

    // Solo para el administrador: ve incluso las inactivas, para poder reactivarlas
    @Transactional(readOnly = true)
    public List<CategoriaResponse> listarTodas() {
        return categoriaRepository.findAll().stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Transactional
    public CategoriaResponse crear(CategoriaRequest request) {
        // Validamos duplicados nosotros mismos, para dar un mensaje claro
        // en vez de dejar que falle por la restricción UNIQUE de la BD
        boolean existe = categoriaRepository.findAll().stream()
                .anyMatch(c -> c.getNombre().equalsIgnoreCase(request.getNombre()));
        if (existe) {
            throw new RuntimeException("Ya existe una categoría con ese nombre");
        }

        CategoriaSuministro categoria = new CategoriaSuministro();
        categoria.setNombre(request.getNombre());
        categoria.setDescripcion(request.getDescripcion());
        categoria.setActivo(true);
        categoria.setFechaCreacion(FechaHora.ahoraUtc());
        categoria.setFechaActualizacion(FechaHora.ahoraUtc());
        categoria = categoriaRepository.save(categoria);

        return convertirADTO(categoria);
    }

    @Transactional
    public CategoriaResponse actualizar(Long id, CategoriaRequest request) {
        CategoriaSuministro categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada"));

        categoria.setNombre(request.getNombre());
        categoria.setDescripcion(request.getDescripcion());
        categoria.setFechaActualizacion(FechaHora.ahoraUtc());
        categoria = categoriaRepository.save(categoria);

        return convertirADTO(categoria);
    }

    // No eliminamos físicamente (DELETE), porque "suministro" tiene una FK
    // hacia "categoria_suministro" — borrarla de verdad rompería esa relación.
    // En vez de eso, hacemos un "soft delete" cambiando activo a false,
    // que es un patrón común y seguro para catálogos que ya tienen datos ligados
    @Transactional
    public void desactivar(Long id) {
        CategoriaSuministro categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada"));
        categoria.setActivo(false);
        categoria.setFechaActualizacion(FechaHora.ahoraUtc());
        categoriaRepository.save(categoria);
    }

    @Transactional
    public void reactivar(Long id) {
        CategoriaSuministro categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada"));
        categoria.setActivo(true);
        categoria.setFechaActualizacion(FechaHora.ahoraUtc());
        categoriaRepository.save(categoria);
    }

    private CategoriaResponse convertirADTO(CategoriaSuministro c) {
        return new CategoriaResponse(c.getId(), c.getNombre(), c.getDescripcion(), c.getActivo());
    }
}
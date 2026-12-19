package com.puntosacopio.backend.service;

import com.puntosacopio.backend.dto.PresentacionResponse;
import com.puntosacopio.backend.dto.SuministroRequest;
import com.puntosacopio.backend.dto.SuministroResponse;
import com.puntosacopio.backend.entity.CategoriaSuministro;
import com.puntosacopio.backend.entity.Suministro;
import com.puntosacopio.backend.entity.UnidadMedida;
import com.puntosacopio.backend.repository.CategoriaSuministroRepository;
import com.puntosacopio.backend.repository.PresentacionSuministroRepository;
import com.puntosacopio.backend.repository.SuministroRepository;
import com.puntosacopio.backend.repository.UnidadMedidaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.puntosacopio.backend.util.FechaHora;
import java.util.List;

@Service
public class SuministroService {

    private final SuministroRepository suministroRepository;
    private final CategoriaSuministroRepository categoriaRepository;
    private final UnidadMedidaRepository unidadRepository;
    private final PresentacionSuministroRepository presentacionRepository;

    public SuministroService(SuministroRepository suministroRepository,
                              CategoriaSuministroRepository categoriaRepository,
                              UnidadMedidaRepository unidadRepository,
                              PresentacionSuministroRepository presentacionRepository) {
        this.suministroRepository = suministroRepository;
        this.categoriaRepository = categoriaRepository;
        this.unidadRepository = unidadRepository;
        this.presentacionRepository = presentacionRepository;
    }

    // Público: catálogo completo con sus presentaciones, para que el
    // responsable sepa qué puede registrar en inventario/necesidades
    @Transactional(readOnly = true)
    public List<SuministroResponse> listarActivos() {
        return suministroRepository.findAll().stream()
                .filter(Suministro::getActivo)
                .map(this::convertirADTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SuministroResponse> listarTodos() {
        return suministroRepository.findAll().stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Transactional
    public SuministroResponse crear(SuministroRequest request) {
        boolean existe = suministroRepository.findAll().stream()
                .anyMatch(s -> s.getNombre().equalsIgnoreCase(request.getNombre()));
        if (existe) {
            throw new RuntimeException("Ya existe un suministro con ese nombre");
        }

        CategoriaSuministro categoria = categoriaRepository.findById(request.getCategoriaId())
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada"));

        UnidadMedida unidadBase = unidadRepository.findById(request.getUnidadBaseId())
                .orElseThrow(() -> new RuntimeException("Unidad de medida no encontrada"));

        Suministro suministro = new Suministro();
        suministro.setNombre(request.getNombre());
        suministro.setDescripcion(request.getDescripcion());
        suministro.setCategoria(categoria);
        suministro.setUnidadBase(unidadBase);
        suministro.setActivo(true);
        // creadoPor queda en null aquí: este método es exclusivo del administrador
        // creando directamente. Cuando implementemos SolicitudSuministro (fase 9),
        // ahí sí se asignará el usuario responsable que lo propuso originalmente
        suministro.setFechaCreacion(FechaHora.ahoraUtc());
        suministro.setFechaActualizacion(FechaHora.ahoraUtc());
        suministro = suministroRepository.save(suministro);

        return convertirADTO(suministro);
    }

    @Transactional
    public void desactivar(Long id) {
        Suministro suministro = suministroRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Suministro no encontrado"));
        suministro.setActivo(false);
        suministro.setFechaActualizacion(FechaHora.ahoraUtc());
        suministroRepository.save(suministro);
    }

    @Transactional
    public void reactivar(Long id) {
        Suministro suministro = suministroRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Suministro no encontrado"));
        suministro.setActivo(true);
        suministro.setFechaActualizacion(FechaHora.ahoraUtc());
        suministroRepository.save(suministro);
    }

    // Convierte la entidad a DTO, incluyendo sus presentaciones activas
    private SuministroResponse convertirADTO(Suministro s) {
        SuministroResponse dto = new SuministroResponse();
        dto.setId(s.getId());
        dto.setNombre(s.getNombre());
        dto.setDescripcion(s.getDescripcion());
        dto.setCategoriaNombre(s.getCategoria().getNombre());
        dto.setUnidadBaseNombre(s.getUnidadBase().getNombre());
        dto.setUnidadBaseAbreviatura(s.getUnidadBase().getAbreviatura());
        dto.setActivo(s.getActivo());

        List<PresentacionResponse> presentaciones = presentacionRepository.findAll().stream()
                .filter(p -> p.getSuministro().getId().equals(s.getId()) && p.getActivo())
                .map(p -> new PresentacionResponse(
                        p.getId(),
                        p.getNombre(),
                        p.getCantidad(),
                        p.getUnidad().getAbreviatura(),
                        p.getFactorConversion(),
                        p.getActivo()
                ))
                .toList();
        dto.setPresentaciones(presentaciones);

        return dto;
    }
}
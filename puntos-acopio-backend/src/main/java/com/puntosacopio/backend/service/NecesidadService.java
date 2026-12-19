package com.puntosacopio.backend.service;

import com.puntosacopio.backend.dto.NecesidadRequest;
import com.puntosacopio.backend.dto.NecesidadResponse;
import com.puntosacopio.backend.entity.*;
import com.puntosacopio.backend.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.puntosacopio.backend.util.FechaHora;
import java.util.List;

@Service
public class NecesidadService {

    private final NecesidadRepository necesidadRepository;
    private final PresentacionSuministroRepository presentacionRepository;
    private final PuntoAcopioRepository puntoAcopioRepository;

    public NecesidadService(NecesidadRepository necesidadRepository,
                             PresentacionSuministroRepository presentacionRepository,
                             PuntoAcopioRepository puntoAcopioRepository) {
        this.necesidadRepository = necesidadRepository;
        this.presentacionRepository = presentacionRepository;
        this.puntoAcopioRepository = puntoAcopioRepository;
    }

    // Público: necesidades ACTIVAS de un punto específico
    // (esto es lo que un ciudadano ve al consultar un punto en el mapa)
    @Transactional(readOnly = true)
    public List<NecesidadResponse> listarNecesidadesActivasDePunto(Long puntoId) {
        return necesidadRepository.findAll().stream()
                .filter(n -> n.getPunto().getId().equals(puntoId) && n.getEstado() == EstadoNecesidad.ACTIVA)
                .map(this::convertirADTO)
                .toList();
    }

    // Para el responsable: TODAS sus necesidades (activas, cubiertas, canceladas)
    @Transactional(readOnly = true)
    public List<NecesidadResponse> listarMisNecesidades(Long usuarioId) {
        PuntoAcopio punto = buscarPuntoDelResponsable(usuarioId);
        return necesidadRepository.findAll().stream()
                .filter(n -> n.getPunto().getId().equals(punto.getId()))
                .map(this::convertirADTO)
                .toList();
    }

    @Transactional
    public NecesidadResponse crear(Long usuarioId, NecesidadRequest request) {
        PuntoAcopio punto = buscarPuntoDelResponsable(usuarioId);

        PresentacionSuministro presentacion = presentacionRepository.findById(request.getPresentacionId())
                .orElseThrow(() -> new RuntimeException("Presentación no encontrada"));

        // ============================================
        // AQUÍ VALIDAMOS LA REGLA DE NEGOCIO CLAVE:
        // no puede haber dos necesidades ACTIVAS para el mismo punto +
        // la misma presentación al mismo tiempo (tu índice único parcial
        // en PostgreSQL ya lo garantiza a nivel de base de datos, pero
        // validarlo aquí nos permite dar un mensaje de error claro,
        // en vez de una excepción críptica de violación de índice)
        // ============================================
        boolean yaExisteActiva = necesidadRepository.findAll().stream()
                .anyMatch(n -> n.getPunto().getId().equals(punto.getId())
                        && n.getPresentacion().getId().equals(presentacion.getId())
                        && n.getEstado() == EstadoNecesidad.ACTIVA);

        if (yaExisteActiva) {
            throw new RuntimeException(
                    "Ya existe una necesidad activa para esta presentación. " +
                    "Actualiza la existente o márcala como cubierta/cancelada antes de crear una nueva."
            );
        }

        if (request.getCantidadNecesaria() == null
                || request.getCantidadNecesaria().compareTo(java.math.BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("La cantidad necesaria debe ser mayor que cero");
        }

        PrioridadNecesidad prioridad;
        try {
            prioridad = request.getPrioridad() != null
                    ? PrioridadNecesidad.valueOf(request.getPrioridad().toUpperCase())
                    : PrioridadNecesidad.MEDIA; // valor por defecto si no la envían
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Prioridad inválida: " + request.getPrioridad());
        }

        Necesidad necesidad = new Necesidad();
        necesidad.setPunto(punto);
        necesidad.setPresentacion(presentacion);
        necesidad.setCantidadNecesaria(request.getCantidadNecesaria());
        necesidad.setPrioridad(prioridad);
        necesidad.setEstado(EstadoNecesidad.ACTIVA);
        necesidad.setDescripcion(request.getDescripcion());
        necesidad.setFechaCreacion(FechaHora.ahoraUtc());
        necesidad.setFechaActualizacion(FechaHora.ahoraUtc());
        necesidad = necesidadRepository.save(necesidad);

        // Nota: aquí, en la fase 10, agregaremos la creación de una
        // Notificacion tipo NECESIDAD_ACTUALIZADA. Por ahora, la necesidad
        // queda registrada y visible públicamente de inmediato

        return convertirADTO(necesidad);
    }

    // Actualiza cantidad/prioridad/descripción de una necesidad ACTIVA existente
    // (útil si, por ejemplo, la cantidad necesaria cambió, sin tener que
    // cancelar y crear una nueva)
    @Transactional
    public NecesidadResponse actualizar(Long usuarioId, Long necesidadId, NecesidadRequest request) {
        Necesidad necesidad = buscarNecesidadDelResponsable(usuarioId, necesidadId);

        if (necesidad.getEstado() != EstadoNecesidad.ACTIVA) {
            throw new RuntimeException("Solo se pueden editar necesidades activas");
        }

        if (request.getCantidadNecesaria() == null
                || request.getCantidadNecesaria().compareTo(java.math.BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("La cantidad necesaria debe ser mayor que cero");
        }

        necesidad.setCantidadNecesaria(request.getCantidadNecesaria());
        necesidad.setDescripcion(request.getDescripcion());

        if (request.getPrioridad() != null) {
            try {
                necesidad.setPrioridad(PrioridadNecesidad.valueOf(request.getPrioridad().toUpperCase()));
            } catch (IllegalArgumentException e) {
                throw new RuntimeException("Prioridad inválida: " + request.getPrioridad());
            }
        }

        necesidad.setFechaActualizacion(FechaHora.ahoraUtc());
        necesidad = necesidadRepository.save(necesidad);

        return convertirADTO(necesidad);
    }

    // Marca la necesidad como CUBIERTA (ya se completó, sea porque llegaron
    // donaciones o porque el responsable decide que ya no falta)
    @Transactional
    public void marcarCubierta(Long usuarioId, Long necesidadId) {
        Necesidad necesidad = buscarNecesidadDelResponsable(usuarioId, necesidadId);
        necesidad.setEstado(EstadoNecesidad.CUBIERTA);
        necesidad.setFechaActualizacion(FechaHora.ahoraUtc());
        necesidadRepository.save(necesidad);
    }

    // Marca la necesidad como CANCELADA (ya no aplica, por ejemplo,
    // se registró por error)
    @Transactional
    public void cancelar(Long usuarioId, Long necesidadId) {
        Necesidad necesidad = buscarNecesidadDelResponsable(usuarioId, necesidadId);
        necesidad.setEstado(EstadoNecesidad.CANCELADA);
        necesidad.setFechaActualizacion(FechaHora.ahoraUtc());
        necesidadRepository.save(necesidad);
    }

    // --- Métodos privados reutilizados ---

    private PuntoAcopio buscarPuntoDelResponsable(Long usuarioId) {
        return puntoAcopioRepository.findAll().stream()
                .filter(p -> p.getResponsable().getId().equals(usuarioId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Aún no has registrado tu punto de acopio"));
    }

    // Busca una necesidad y verifica que pertenezca al punto del responsable
    // autenticado, para que nadie pueda editar necesidades de otro punto
    // solo adivinando el id en la URL
    private Necesidad buscarNecesidadDelResponsable(Long usuarioId, Long necesidadId) {
        PuntoAcopio punto = buscarPuntoDelResponsable(usuarioId);

        Necesidad necesidad = necesidadRepository.findById(necesidadId)
                .orElseThrow(() -> new RuntimeException("Necesidad no encontrada"));

        if (!necesidad.getPunto().getId().equals(punto.getId())) {
            throw new RuntimeException("No tienes permiso sobre esta necesidad");
        }

        return necesidad;
    }

    private NecesidadResponse convertirADTO(Necesidad n) {
        NecesidadResponse dto = new NecesidadResponse();
        dto.setId(n.getId());
        dto.setPuntoId(n.getPunto().getId());
        dto.setPuntoNombre(n.getPunto().getNombre());
        dto.setSuministroNombre(n.getPresentacion().getSuministro().getNombre());
        dto.setPresentacionNombre(n.getPresentacion().getNombre());
        dto.setCantidadNecesaria(n.getCantidadNecesaria());
        dto.setUnidadAbreviatura(n.getPresentacion().getUnidad().getAbreviatura());
        dto.setPrioridad(n.getPrioridad().name());
        dto.setEstado(n.getEstado().name());
        dto.setDescripcion(n.getDescripcion());
        dto.setFechaCreacion(n.getFechaCreacion());
        return dto;
    }
}
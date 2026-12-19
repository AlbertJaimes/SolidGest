package com.puntosacopio.backend.service;

import com.puntosacopio.backend.dto.AprobarSolicitudSuministroRequest;
import com.puntosacopio.backend.dto.SolicitudSuministroRequest;
import com.puntosacopio.backend.dto.SolicitudSuministroResponse;
import com.puntosacopio.backend.entity.*;
import com.puntosacopio.backend.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.puntosacopio.backend.entity.TipoNotificacion;


import com.puntosacopio.backend.util.FechaHora;
import java.util.List;

@Service
public class SolicitudSuministroService {

    private final SolicitudSuministroRepository solicitudRepository;
    private final CategoriaSuministroRepository categoriaRepository;
    private final UnidadMedidaRepository unidadRepository;
    private final SuministroRepository suministroRepository;
    private final UsuarioRepository usuarioRepository;
    private final NotificacionService notificacionService;


    public SolicitudSuministroService(SolicitudSuministroRepository solicitudRepository,
                                       CategoriaSuministroRepository categoriaRepository,
                                       UnidadMedidaRepository unidadRepository,
                                       SuministroRepository suministroRepository,
                                       UsuarioRepository usuarioRepository,
                                       NotificacionService notificacionService) {
        this.solicitudRepository = solicitudRepository;
        this.categoriaRepository = categoriaRepository;
        this.unidadRepository = unidadRepository;
        this.suministroRepository = suministroRepository;
        this.usuarioRepository = usuarioRepository;
        this.notificacionService = notificacionService;
    }

    // ============================================
    // RESPONSABLE: crear la propuesta
    // ============================================
    @Transactional
    public SolicitudSuministroResponse crear(Long usuarioId, SolicitudSuministroRequest request) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Validamos que no exista ya un suministro activo con ese mismo nombre
        // en el catálogo — no tendría sentido proponer algo que ya existe
        boolean yaExiste = suministroRepository.findAll().stream()
                .anyMatch(s -> s.getNombre().equalsIgnoreCase(request.getNombrePropuesto()));
        if (yaExiste) {
            throw new RuntimeException("Ya existe un suministro con ese nombre en el catálogo");
        }

        CategoriaSuministro categoria = null;
        if (request.getCategoriaId() != null) {
            categoria = categoriaRepository.findById(request.getCategoriaId())
                    .orElseThrow(() -> new RuntimeException("Categoría no encontrada"));
        }

        SolicitudSuministro solicitud = new SolicitudSuministro();
        solicitud.setUsuario(usuario);
        solicitud.setNombrePropuesto(request.getNombrePropuesto());
        solicitud.setCategoria(categoria);
        solicitud.setDescripcion(request.getDescripcion());
        solicitud.setEstado(EstadoSolicitud.PENDIENTE);
        solicitud.setFechaSolicitud(FechaHora.ahoraUtc());
        solicitud = solicitudRepository.save(solicitud);

        return convertirADTO(solicitud);
    }

    // Lista las propuestas del responsable autenticado (todas, sin importar estado)
    @Transactional(readOnly = true)
    public List<SolicitudSuministroResponse> listarMias(Long usuarioId) {
        return solicitudRepository.findAll().stream()
                .filter(s -> s.getUsuario().getId().equals(usuarioId))
                .map(this::convertirADTO)
                .toList();
    }

    // ============================================
    // ADMINISTRADOR: revisar, aprobar o rechazar
    // ============================================
    @Transactional(readOnly = true)
    public List<SolicitudSuministroResponse> listarPendientes() {
        return solicitudRepository.findAll().stream()
                .filter(s -> s.getEstado() == EstadoSolicitud.PENDIENTE)
                .map(this::convertirADTO)
                .toList();
    }

    @Transactional
    public SolicitudSuministroResponse aprobar(Long solicitudId, Long administradorId,
                                                AprobarSolicitudSuministroRequest request) {

        SolicitudSuministro solicitud = solicitudRepository.findById(solicitudId)
                .orElseThrow(() -> new RuntimeException("Solicitud no encontrada"));

        if (solicitud.getEstado() != EstadoSolicitud.PENDIENTE) {
            throw new RuntimeException("Esta solicitud ya fue procesada anteriormente");
        }

        Usuario administrador = usuarioRepository.findById(administradorId)
                .orElseThrow(() -> new RuntimeException("Administrador no encontrado"));

        UnidadMedida unidadBase = unidadRepository.findById(request.getUnidadBaseId())
                .orElseThrow(() -> new RuntimeException("Unidad de medida no encontrada"));

        // El admin puede usar la categoría que el responsable sugirió,
        // o cambiarla si envía una distinta en el request de aprobación
        CategoriaSuministro categoria;
        if (request.getCategoriaId() != null) {
            categoria = categoriaRepository.findById(request.getCategoriaId())
                    .orElseThrow(() -> new RuntimeException("Categoría no encontrada"));
        } else if (solicitud.getCategoria() != null) {
            categoria = solicitud.getCategoria();
        } else {
            throw new RuntimeException("Debes indicar una categoría para aprobar esta solicitud");
        }

        // El nombre final puede ser el propuesto originalmente, o uno ajustado
        // por el admin (por ejemplo, para estandarizar mayúsculas/redacción)
        String nombreFinal = request.getNombreFinal() != null && !request.getNombreFinal().isBlank()
                ? request.getNombreFinal()
                : solicitud.getNombrePropuesto();

        // Verificamos de nuevo el duplicado (por si otro suministro con ese
        // nombre se creó DESPUÉS de que se hizo esta solicitud, mientras
        // estaba pendiente)
        boolean yaExiste = suministroRepository.findAll().stream()
                .anyMatch(s -> s.getNombre().equalsIgnoreCase(nombreFinal));
        if (yaExiste) {
            throw new RuntimeException("Ya existe un suministro con el nombre: " + nombreFinal);
        }

        // Creamos el Suministro real en el catálogo
        Suministro suministro = new Suministro();
        suministro.setNombre(nombreFinal);
        suministro.setDescripcion(solicitud.getDescripcion());
        suministro.setCategoria(categoria);
        suministro.setUnidadBase(unidadBase);
        suministro.setActivo(true);
        // A diferencia de cuando el admin crea un suministro directamente
        // (fase 6.5, donde creadoPor quedaba null), aquí SÍ registramos
        // quién lo propuso originalmente — es información valiosa para
        // el historial y para reconocer la participación de los responsables
        suministro.setCreadoPor(solicitud.getUsuario());
        suministro.setFechaCreacion(FechaHora.ahoraUtc());
        suministro.setFechaActualizacion(FechaHora.ahoraUtc());
        suministroRepository.save(suministro);

        // Actualizamos la solicitud con el resultado
        solicitud.setEstado(EstadoSolicitud.APROBADA);
        solicitud.setAdministrador(administrador);
        solicitud.setFechaRespuesta(FechaHora.ahoraUtc());
        solicitud = solicitudRepository.save(solicitud);

        // Nota: en la fase 10 agregaremos aquí la notificación
        // SOLICITUD_SUMINISTRO_APROBADA hacia el responsable
        notificacionService.crearNotificacion(
                solicitud.getUsuario(),
                TipoNotificacion.SOLICITUD_SUMINISTRO_APROBADA,
                "Tu propuesta de suministro fue aprobada",
                "El suministro \"" + nombreFinal + "\" que propusiste ya está disponible en el catálogo."
        );

        return convertirADTO(solicitud);
    }

    @Transactional
    public SolicitudSuministroResponse rechazar(Long solicitudId, Long administradorId, String observacion) {

        SolicitudSuministro solicitud = solicitudRepository.findById(solicitudId)
                .orElseThrow(() -> new RuntimeException("Solicitud no encontrada"));

        if (solicitud.getEstado() != EstadoSolicitud.PENDIENTE) {
            throw new RuntimeException("Esta solicitud ya fue procesada anteriormente");
        }

        if (observacion == null || observacion.isBlank()) {
            throw new RuntimeException("Debes indicar el motivo del rechazo");
        }

        Usuario administrador = usuarioRepository.findById(administradorId)
                .orElseThrow(() -> new RuntimeException("Administrador no encontrado"));

        solicitud.setEstado(EstadoSolicitud.RECHAZADA);
        solicitud.setAdministrador(administrador);
        solicitud.setObservacionAdmin(observacion);
        solicitud.setFechaRespuesta(FechaHora.ahoraUtc());
        solicitud = solicitudRepository.save(solicitud);
        
        notificacionService.crearNotificacion(
                solicitud.getUsuario(),
                TipoNotificacion.SOLICITUD_SUMINISTRO_RECHAZADA,
                "Tu propuesta de suministro fue rechazada",
                "Motivo: " + observacion
        );

        return convertirADTO(solicitud);
    }

    private SolicitudSuministroResponse convertirADTO(SolicitudSuministro s) {
        SolicitudSuministroResponse dto = new SolicitudSuministroResponse();
        dto.setId(s.getId());
        dto.setUsuarioNombre(s.getUsuario().getNombre() + " " + s.getUsuario().getApellido());
        dto.setNombrePropuesto(s.getNombrePropuesto());
        dto.setCategoriaNombre(s.getCategoria() != null ? s.getCategoria().getNombre() : null);
        dto.setDescripcion(s.getDescripcion());
        dto.setEstado(s.getEstado().name());
        dto.setObservacionAdmin(s.getObservacionAdmin());
        dto.setFechaSolicitud(s.getFechaSolicitud());
        dto.setFechaRespuesta(s.getFechaRespuesta());
        return dto;
    }
}
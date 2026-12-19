package com.puntosacopio.backend.service;

import com.puntosacopio.backend.entity.*;
import com.puntosacopio.backend.repository.SolicitudRegistroRepository;
import com.puntosacopio.backend.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.puntosacopio.backend.entity.TipoNotificacion;


import com.puntosacopio.backend.util.FechaHora;
import java.util.List;

@Service
public class SolicitudRegistroService {

    private final SolicitudRegistroRepository solicitudRegistroRepository;
    private final UsuarioRepository usuarioRepository;
    private final NotificacionService notificacionService;


    public SolicitudRegistroService(SolicitudRegistroRepository solicitudRegistroRepository,
                                     UsuarioRepository usuarioRepository,
                                     NotificacionService notificacionService) {
        this.solicitudRegistroRepository = solicitudRegistroRepository;
        this.usuarioRepository = usuarioRepository;
        this.notificacionService = notificacionService;
    }

    // Lista todas las solicitudes que el administrador todavía debe revisar
    public List<SolicitudRegistro> listarPendientes() {
        // findAll() trae TODAS, así que filtramos en memoria por ahora.
        // Cuando tengamos más volumen de datos, esto se puede optimizar
        // agregando un método findByEstado() al repository (igual que
        // hicimos con findByEmail en UsuarioRepository), pero para el
        // alcance de este proyecto no es necesario todavía
        return solicitudRegistroRepository.findAll().stream()
                .filter(s -> s.getEstado() == EstadoSolicitud.PENDIENTE)
                .toList();
    }

    // @Transactional: si falla el guardado de la SolicitudRegistro,
    // también se revierte el cambio de estado del Usuario — ambos
    // deben quedar sincronizados siempre, nunca uno sin el otro
    @Transactional
    public void aprobar(Long solicitudId, Long administradorId) {

        SolicitudRegistro solicitud = solicitudRegistroRepository.findById(solicitudId)
                .orElseThrow(() -> new RuntimeException("Solicitud no encontrada"));

        // Evitamos volver a procesar una solicitud que ya fue resuelta antes
        // (por ejemplo, si el admin hace doble click accidental en "aprobar")
        if (solicitud.getEstado() != EstadoSolicitud.PENDIENTE) {
            throw new RuntimeException("Esta solicitud ya fue procesada anteriormente");
        }

        Usuario administrador = usuarioRepository.findById(administradorId)
                .orElseThrow(() -> new RuntimeException("Administrador no encontrado"));

        // Activamos al usuario solicitante: a partir de aquí ya puede iniciar sesión
        Usuario usuario = solicitud.getUsuario();
        usuario.setEstado(EstadoUsuario.ACTIVO);
        usuario.setFechaActualizacion(FechaHora.ahoraUtc());
        usuarioRepository.save(usuario);

        // Actualizamos la solicitud con el resultado de la revisión
        solicitud.setEstado(EstadoSolicitud.APROBADA);
        solicitud.setAdministrador(administrador);
        solicitud.setFechaRespuesta(FechaHora.ahoraUtc());
        solicitudRegistroRepository.save(solicitud);
        

        // Nota: aquí, en la fase 10 (Notificaciones), vamos a agregar la
        // creación de una Notificacion de tipo CUENTA_APROBADA y el envío
        // del correo correspondiente. Por ahora, la aprobación queda
        // completa a nivel de datos, pero el usuario no se entera todavía
        // salvo que intente iniciar sesión
        
        notificacionService.crearNotificacion(
                usuario,
                TipoNotificacion.CUENTA_APROBADA,
                "Tu cuenta ha sido aprobada",
                "¡Buenas noticias! Tu solicitud de registro como responsable fue aprobada. " +
                "Ya puedes iniciar sesión y registrar tu punto de acopio."
        );
    }

    @Transactional
    public void rechazar(Long solicitudId, Long administradorId, String observacion) {

        SolicitudRegistro solicitud = solicitudRegistroRepository.findById(solicitudId)
                .orElseThrow(() -> new RuntimeException("Solicitud no encontrada"));

        if (solicitud.getEstado() != EstadoSolicitud.PENDIENTE) {
            throw new RuntimeException("Esta solicitud ya fue procesada anteriormente");
        }

        // A diferencia de la aprobación, aquí SÍ exigimos una observación:
        // el solicitante merece saber por qué fue rechazado
        if (observacion == null || observacion.isBlank()) {
            throw new RuntimeException("Debes indicar el motivo del rechazo");
        }

        Usuario administrador = usuarioRepository.findById(administradorId)
                .orElseThrow(() -> new RuntimeException("Administrador no encontrado"));

        // Dejamos al usuario en SUSPENDIDO (no lo borramos): así queda
        // constancia de que existió el intento de registro, y el email
        // ya no queda libre para que alguien más intente registrarse con él
        Usuario usuario = solicitud.getUsuario();
        usuario.setEstado(EstadoUsuario.SUSPENDIDO);
        usuario.setFechaActualizacion(FechaHora.ahoraUtc());
        usuarioRepository.save(usuario);

        solicitud.setEstado(EstadoSolicitud.RECHAZADA);
        solicitud.setAdministrador(administrador);
        solicitud.setObservacionAdmin(observacion);
        solicitud.setFechaRespuesta(FechaHora.ahoraUtc());
        solicitudRegistroRepository.save(solicitud);
        
        notificacionService.crearNotificacion(
                usuario,
                TipoNotificacion.CUENTA_RECHAZADA,
                "Tu solicitud de registro fue rechazada",
                "Lamentablemente tu solicitud de registro no fue aprobada. Motivo: " + observacion
        );
    }
}
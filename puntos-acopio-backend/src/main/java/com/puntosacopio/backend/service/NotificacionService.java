package com.puntosacopio.backend.service;

import com.puntosacopio.backend.dto.NotificacionResponse;
import com.puntosacopio.backend.entity.Notificacion;
import com.puntosacopio.backend.entity.TipoNotificacion;
import com.puntosacopio.backend.entity.Usuario;
import com.puntosacopio.backend.repository.NotificacionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificacionService {

    private final NotificacionRepository notificacionRepository;
    private final EmailService emailService;

    public NotificacionService(NotificacionRepository notificacionRepository, EmailService emailService) {
        this.notificacionRepository = notificacionRepository;
        this.emailService = emailService;
    }

    // ============================================
    // MÉTODO REUTILIZABLE: lo van a llamar otros services
    // (SolicitudRegistroService, SolicitudSuministroService, etc.)
    // cada vez que ocurra un evento relevante para un usuario
    // ============================================
    @Transactional
    public void crearNotificacion(Usuario destinatario, TipoNotificacion tipo, String titulo, String mensaje) {

        Notificacion notificacion = new Notificacion();
        notificacion.setUsuario(destinatario);
        notificacion.setTipo(tipo);
        notificacion.setTitulo(titulo);
        notificacion.setMensaje(mensaje);
        notificacion.setLeida(false);
        notificacion.setEnviadaEmail(false);
        notificacion.setFechaCreacion(LocalDateTime.now());
        notificacionRepository.save(notificacion);

        // Intentamos enviar el correo, pero SIN dejar que un fallo de email
        // tumbe la operación principal (aprobar una solicitud, por ejemplo).
        // Si el envío fue exitoso, marcamos enviadaEmail=true y guardamos
        // la fecha; si falla (ej: SMTP mal configurado), simplemente queda
        // en false y seguimos — el usuario igual ve la notificación interna
        try {
            emailService.enviarCorreo(destinatario.getEmail(), titulo, mensaje);
            notificacion.setEnviadaEmail(true);
            notificacion.setFechaEnvioEmail(LocalDateTime.now());
            notificacionRepository.save(notificacion);
        } catch (Exception e) {
            // No relanzamos la excepción: el email es un "extra", no debe
            // romper el flujo principal de negocio (aprobar/rechazar, etc.)
            System.err.println("No se pudo enviar el correo a " + destinatario.getEmail()
                    + ": " + e.getMessage());
        }
    }

    // ============================================
    // Consulta de notificaciones (para cualquier usuario autenticado,
    // sea ADMINISTRADOR o RESPONSABLE)
    // ============================================
    @Transactional(readOnly = true)
    public List<NotificacionResponse> listarMias(Long usuarioId) {
        return notificacionRepository.findAll().stream()
                .filter(n -> n.getUsuario().getId().equals(usuarioId))
                .sorted((a, b) -> b.getFechaCreacion().compareTo(a.getFechaCreacion())) // más reciente primero
                .map(this::convertirADTO)
                .toList();
    }

    @Transactional
    public void marcarLeida(Long usuarioId, Long notificacionId) {
        Notificacion notificacion = notificacionRepository.findById(notificacionId)
                .orElseThrow(() -> new RuntimeException("Notificación no encontrada"));

        // Verificamos que la notificación realmente pertenezca a quien
        // está pidiendo marcarla como leída
        if (!notificacion.getUsuario().getId().equals(usuarioId)) {
            throw new RuntimeException("No tienes permiso sobre esta notificación");
        }

        notificacion.setLeida(true);
        notificacionRepository.save(notificacion);
    }

    private NotificacionResponse convertirADTO(Notificacion n) {
        return new NotificacionResponse(
                n.getId(),
                n.getTipo().name(),
                n.getTitulo(),
                n.getMensaje(),
                n.getLeida(),
                n.getFechaCreacion()
        );
    }
}
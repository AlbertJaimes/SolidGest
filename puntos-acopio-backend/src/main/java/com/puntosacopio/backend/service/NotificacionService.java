package com.puntosacopio.backend.service;

import com.puntosacopio.backend.dto.NotificacionResponse;
import com.puntosacopio.backend.entity.Notificacion;
import com.puntosacopio.backend.entity.TipoNotificacion;
import com.puntosacopio.backend.entity.Usuario;
import com.puntosacopio.backend.exception.ApiException;
import com.puntosacopio.backend.repository.NotificacionRepository;
import com.puntosacopio.backend.util.FechaHora;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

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
        notificacion.setFechaCreacion(FechaHora.ahoraUtc());
        notificacionRepository.save(notificacion);

        // El correo sale después de confirmar la transacción y en segundo plano.
        // Así aprobar o rechazar no se queda esperando a Gmail.
        Long notificacionId = notificacion.getId();
        String email = destinatario.getEmail();
        Runnable enviar = () -> emailService.enviarYMarcar(notificacionId, email, titulo, mensaje);
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    enviar.run();
                }
            });
        } else {
            enviar.run();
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
                .orElseThrow(() -> ApiException.noEncontrado("Notificación no encontrada"));

        // Verificamos que la notificación realmente pertenezca a quien
        // está pidiendo marcarla como leída
        if (!notificacion.getUsuario().getId().equals(usuarioId)) {
            throw ApiException.prohibido("No tienes permiso sobre esta notificación");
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
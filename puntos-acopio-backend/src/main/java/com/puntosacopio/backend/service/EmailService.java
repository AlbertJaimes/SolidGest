package com.puntosacopio.backend.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.puntosacopio.backend.repository.NotificacionRepository;
import com.puntosacopio.backend.util.FechaHora;

@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final NotificacionRepository notificacionRepository;

    public EmailService(JavaMailSender mailSender, NotificacionRepository notificacionRepository) {
        this.mailSender = mailSender;
        this.notificacionRepository = notificacionRepository;
    }

    public void enviarCorreo(String destinatario, String asunto, String contenido) {
        SimpleMailMessage mensaje = new SimpleMailMessage();
        mensaje.setTo(destinatario);
        mensaje.setSubject(asunto);
        mensaje.setText(contenido);
        mailSender.send(mensaje);
    }

    @Async
    public void enviarYMarcar(Long notificacionId, String destinatario, String asunto, String contenido) {
        try {
            enviarCorreo(destinatario, asunto, contenido);
            notificacionRepository.findById(notificacionId).ifPresent(notificacion -> {
                notificacion.setEnviadaEmail(true);
                notificacion.setFechaEnvioEmail(FechaHora.ahoraUtc());
                notificacionRepository.save(notificacion);
            });
        } catch (Exception e) {
            System.err.println("No se pudo enviar el correo a " + destinatario + ": " + e.getMessage());
        }
    }
}

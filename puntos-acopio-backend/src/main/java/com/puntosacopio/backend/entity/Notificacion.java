package com.puntosacopio.backend.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.LocalDateTime;

@Entity
@Table(name = "notificacion")
public class Notificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Para quién es esta notificación
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(nullable = false, columnDefinition = "tipo_notificacion")
    private TipoNotificacion tipo;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String mensaje;

    // Si el usuario ya la marcó como leída dentro del sistema
    @Column(nullable = false)
    private Boolean leida = false;

    // Si YA se envió el correo (independiente de si el usuario la leyó en el sistema)
    // Recuerda: notificación interna y correo son procesos independientes, según tu documento
    @Column(name = "enviada_email", nullable = false)
    private Boolean enviadaEmail = false;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    // Nula hasta que efectivamente se envíe el correo (o si nunca se envía)
    @Column(name = "fecha_envio_email")
    private LocalDateTime fechaEnvioEmail;

    public Notificacion() {}

    // --- Getters y Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }

    public TipoNotificacion getTipo() { return tipo; }
    public void setTipo(TipoNotificacion tipo) { this.tipo = tipo; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getMensaje() { return mensaje; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }

    public Boolean getLeida() { return leida; }
    public void setLeida(Boolean leida) { this.leida = leida; }

    public Boolean getEnviadaEmail() { return enviadaEmail; }
    public void setEnviadaEmail(Boolean enviadaEmail) { this.enviadaEmail = enviadaEmail; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public LocalDateTime getFechaEnvioEmail() { return fechaEnvioEmail; }
    public void setFechaEnvioEmail(LocalDateTime fechaEnvioEmail) { this.fechaEnvioEmail = fechaEnvioEmail; }
}
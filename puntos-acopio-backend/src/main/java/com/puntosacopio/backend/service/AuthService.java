package com.puntosacopio.backend.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.puntosacopio.backend.config.JwtUtil;
import com.puntosacopio.backend.dto.LoginRequest;
import com.puntosacopio.backend.dto.LoginResponse;
import com.puntosacopio.backend.dto.RegistroRequest;
import com.puntosacopio.backend.entity.*;
import com.puntosacopio.backend.exception.ApiException;
import com.puntosacopio.backend.repository.OrganizacionRepository;
import com.puntosacopio.backend.repository.SolicitudRegistroRepository;
import com.puntosacopio.backend.repository.UsuarioRepository;
import com.puntosacopio.backend.util.FechaHora;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final OrganizacionRepository organizacionRepository;
    private final SolicitudRegistroRepository solicitudRegistroRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UsuarioRepository usuarioRepository,
                        OrganizacionRepository organizacionRepository,
                        SolicitudRegistroRepository solicitudRegistroRepository,
                        PasswordEncoder passwordEncoder,
                        JwtUtil jwtUtil) {
        this.usuarioRepository = usuarioRepository;
        this.organizacionRepository = organizacionRepository;
        this.solicitudRegistroRepository = solicitudRegistroRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    // ============================================
    // LOGIN
    // ============================================
    public LoginResponse login(LoginRequest request) {

        // Buscamos el usuario por email. Si no existe, lanzamos una excepción
        // genérica (nunca decimos "el email no existe" por seguridad —
        // esto evita que alguien pueda usar el mensaje de error para
        // adivinar qué emails están registrados en el sistema)
        Usuario usuario = usuarioRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> ApiException.noAutorizado("Credenciales inválidas"));

        // matches() compara la contraseña escrita contra el hash guardado.
        // NUNCA comparamos strings directamente (request.getPassword().equals(usuario.getPassword())),
        // porque la contraseña guardada está encriptada con BCrypt, no en texto plano
        if (!passwordEncoder.matches(request.getPassword(), usuario.getPassword())) {
            throw ApiException.noAutorizado("Credenciales inválidas");
        }

        // Validamos el estado de la cuenta ANTES de generar el token.
        // Esto es lo que impide que alguien PENDIENTE o SUSPENDIDO pueda operar,
        // tal como pide la sección 18 de tu documento
        if (usuario.getEstado() == EstadoUsuario.PENDIENTE) {
            throw ApiException.prohibido("Tu cuenta aún está pendiente de aprobación");
        }
        if (usuario.getEstado() == EstadoUsuario.SUSPENDIDO) {
            throw ApiException.prohibido("Tu cuenta se encuentra suspendida");
        }

        // Todo válido: generamos el token con el email y el rol del usuario
        String token = jwtUtil.generarToken(usuario.getEmail(), usuario.getRol().name());

        return new LoginResponse(token, usuario.getRol().name(), usuario.getNombre());
    }

    // ============================================
    // REGISTRO
    // ============================================
    // @Transactional: si algo falla a mitad de este método (por ejemplo, al guardar
    // la SolicitudRegistro), TODO se revierte automáticamente, incluyendo el Usuario
    // ya guardado. Esto evita dejar datos "a medias" en la base de datos
    // (un usuario creado sin su solicitud correspondiente, por ejemplo)
    @Transactional
    public void registrar(RegistroRequest request) {

        // Verificamos que el email no esté ya registrado
        if (usuarioRepository.findByEmail(request.getEmail()).isPresent()) {
            throw ApiException.conflicto("Ya existe una cuenta con ese email");
        }

        // Si el solicitante indicó datos de organización, la creamos primero
        // (puede ser null si no aplica, según tu diagrama de la sección 8)
        Organizacion organizacion = null;
        if (request.getOrganizacionNombre() != null && !request.getOrganizacionNombre().isBlank()) {
            organizacion = new Organizacion();
            organizacion.setTipo(request.getOrganizacionTipo());
            organizacion.setNombre(request.getOrganizacionNombre());
            organizacion.setIdentificacion(request.getOrganizacionIdentificacion());
            organizacion.setActivo(true);
            organizacion.setFechaCreacion(FechaHora.ahoraUtc());
            organizacion.setFechaActualizacion(FechaHora.ahoraUtc());
            organizacion = organizacionRepository.save(organizacion);
        }

        // Creamos el Usuario en estado PENDIENTE (nunca ACTIVO directamente:
        // según tu flujo, siempre debe pasar por aprobación administrativa)
        Usuario usuario = new Usuario();
        usuario.setNombre(request.getNombre());
        usuario.setApellido(request.getApellido());
        usuario.setEmail(request.getEmail());
        // Aquí es donde efectivamente encriptamos la contraseña antes de guardarla
        usuario.setPassword(passwordEncoder.encode(request.getPassword()));
        usuario.setTelefono(request.getTelefono());
        usuario.setRol(RolUsuario.RESPONSABLE); // Solo se registran RESPONSABLEs por este flujo;
                                                  // el ADMINISTRADOR único no se crea por aquí
        usuario.setEstado(EstadoUsuario.PENDIENTE);
        usuario.setFechaCreacion(FechaHora.ahoraUtc());
        usuario.setFechaActualizacion(FechaHora.ahoraUtc());
        usuario = usuarioRepository.save(usuario);

        // Creamos la SolicitudRegistro asociada, tal como indica tu diagrama de flujo
        SolicitudRegistro solicitud = new SolicitudRegistro();
        solicitud.setUsuario(usuario);
        solicitud.setOrganizacion(organizacion);
        solicitud.setEstado(EstadoSolicitud.PENDIENTE);
        solicitud.setFechaSolicitud(FechaHora.ahoraUtc());
        solicitudRegistroRepository.save(solicitud);

        // Nota: la notificación y el correo al ADMINISTRADOR avisando de la nueva
        // solicitud los vamos a implementar en la fase 10 (Notificaciones),
        // no aquí — por ahora el registro queda completo y a la espera de revisión
    }
}
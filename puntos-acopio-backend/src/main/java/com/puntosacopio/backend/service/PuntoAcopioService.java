package com.puntosacopio.backend.service;

import com.puntosacopio.backend.dto.ActualizarPuntoRequest;
import com.puntosacopio.backend.dto.CrearPuntoRequest;
import com.puntosacopio.backend.dto.HorarioResponse;
import com.puntosacopio.backend.dto.PuntoPublicoResponse;
import com.puntosacopio.backend.entity.EstadoPunto;
import com.puntosacopio.backend.entity.PuntoAcopio;
import com.puntosacopio.backend.entity.Ubicacion;
import com.puntosacopio.backend.entity.Usuario;
import com.puntosacopio.backend.repository.HorarioRepository;
import com.puntosacopio.backend.repository.PuntoAcopioRepository;
import com.puntosacopio.backend.repository.UbicacionRepository;
import com.puntosacopio.backend.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.puntosacopio.backend.util.FechaHora;
import java.util.List;
import java.util.Optional;

@Service
public class PuntoAcopioService {

    // Los 4 repositorios que este servicio necesita:
    // - puntoAcopioRepository: para leer/guardar el punto en sí
    // - horarioRepository: para armar los horarios dentro del DTO público
    // - ubicacionRepository: para crear/actualizar la ubicación asociada
    // - usuarioRepository: para validar que el responsable exista
    private final PuntoAcopioRepository puntoAcopioRepository;
    private final HorarioRepository horarioRepository;
    private final UbicacionRepository ubicacionRepository;
    private final UsuarioRepository usuarioRepository;

    public PuntoAcopioService(PuntoAcopioRepository puntoAcopioRepository,
                               HorarioRepository horarioRepository,
                               UbicacionRepository ubicacionRepository,
                               UsuarioRepository usuarioRepository) {
        this.puntoAcopioRepository = puntoAcopioRepository;
        this.horarioRepository = horarioRepository;
        this.ubicacionRepository = ubicacionRepository;
        this.usuarioRepository = usuarioRepository;
    }

    // ============================================
    // 6.1 — CONSULTA PÚBLICA (sin login)
    // ============================================

    // @Transactional (solo lectura): mantiene la transacción abierta MIENTRAS
    // construimos el DTO, así podemos acceder sin problema a las relaciones
    // LAZY (punto.getUbicacion(), punto.getResponsable()) dentro de este método.
    // readOnly = true es una optimización: le dice a Hibernate que no necesita
    // preparar la transacción para escritura, solo para lectura
    @Transactional(readOnly = true)
    public List<PuntoPublicoResponse> listarPuntosPublicos() {
        return puntoAcopioRepository.findAll().stream()
                // Solo mostramos públicamente los puntos ACTIVOS,
                // nunca los INACTIVOS o CERRADOS
                .filter(p -> p.getEstado() == EstadoPunto.ACTIVO)
                .map(this::convertirADTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public PuntoPublicoResponse obtenerPuntoPublico(Long id) {
        PuntoAcopio punto = puntoAcopioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Punto de acopio no encontrado"));

        if (punto.getEstado() != EstadoPunto.ACTIVO) {
            throw new RuntimeException("Este punto de acopio no está disponible");
        }

        return convertirADTO(punto);
    }

    // ============================================
    // 6.2 — GESTIÓN POR EL RESPONSABLE (con login)
    // ============================================

    @Transactional
    public PuntoPublicoResponse crearPunto(Long usuarioId, CrearPuntoRequest request) {

        Usuario responsable = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Como "responsable_id" es UNIQUE en la BD, validamos ANTES de intentar
        // guardar, para poder devolver un mensaje de error claro en vez de que
        // PostgreSQL rechace el INSERT con una excepción críptica de violación
        // de restricción única
        boolean yaTienePunto = puntoAcopioRepository.findAll().stream()
                .anyMatch(p -> p.getResponsable().getId().equals(usuarioId));
        if (yaTienePunto) {
            throw new RuntimeException("Ya tienes un punto de acopio registrado");
        }

        // Primero creamos y guardamos la Ubicacion (PuntoAcopio depende de que
        // ya exista, porque la FK ubicacion_id es NOT NULL)
        Ubicacion ubicacion = new Ubicacion();
        ubicacion.setDireccion(request.getDireccion());
        ubicacion.setMunicipio(request.getMunicipio());
        ubicacion.setDepartamento(request.getDepartamento());
        ubicacion.setLatitud(request.getLatitud());
        ubicacion.setLongitud(request.getLongitud());
        ubicacion = ubicacionRepository.save(ubicacion);

        // Ahora sí creamos el PuntoAcopio, enlazando responsable y ubicación
        PuntoAcopio punto = new PuntoAcopio();
        punto.setResponsable(responsable);
        punto.setUbicacion(ubicacion);
        punto.setNombre(request.getNombre());
        punto.setDescripcion(request.getDescripcion());
        punto.setTelefono(request.getTelefono());
        punto.setEmail(request.getEmail());
        // Lo creamos directamente ACTIVO: el responsable ya fue aprobado
        // previamente por el administrador en la fase 5, así que no necesita
        // una segunda aprobación para su punto
        punto.setEstado(EstadoPunto.ACTIVO);
        punto.setFechaCreacion(FechaHora.ahoraUtc());
        punto.setFechaActualizacion(FechaHora.ahoraUtc());
        punto = puntoAcopioRepository.save(punto);

        return convertirADTO(punto);
    }

    @Transactional(readOnly = true)
    public PuntoPublicoResponse obtenerMiPunto(Long usuarioId) {
        PuntoAcopio punto = buscarPorResponsable(usuarioId);
        return convertirADTO(punto);
    }

    @Transactional
    public PuntoPublicoResponse actualizarMiPunto(Long usuarioId, ActualizarPuntoRequest request) {
        PuntoAcopio punto = buscarPorResponsable(usuarioId);

        punto.setNombre(request.getNombre());
        punto.setDescripcion(request.getDescripcion());
        punto.setTelefono(request.getTelefono());
        punto.setEmail(request.getEmail());
        punto.setFechaActualizacion(FechaHora.ahoraUtc());

        Ubicacion ubicacion = punto.getUbicacion();
        ubicacion.setDireccion(request.getDireccion());
        ubicacion.setMunicipio(request.getMunicipio());
        ubicacion.setDepartamento(request.getDepartamento());
        ubicacion.setLatitud(request.getLatitud());
        ubicacion.setLongitud(request.getLongitud());
        ubicacionRepository.save(ubicacion);

        punto = puntoAcopioRepository.save(punto);
        return convertirADTO(punto);
    }

    // ============================================
    // MÉTODOS PRIVADOS REUTILIZADOS
    // ============================================

    // Busca el punto asociado a un usuario responsable específico.
    // Usado por obtenerMiPunto() y actualizarMiPunto()
    private PuntoAcopio buscarPorResponsable(Long usuarioId) {
        Optional<PuntoAcopio> punto = puntoAcopioRepository.findAll().stream()
                .filter(p -> p.getResponsable().getId().equals(usuarioId))
                .findFirst();

        return punto.orElseThrow(() ->
                new RuntimeException("Aún no has registrado tu punto de acopio"));
    }

    // Convierte la entidad PuntoAcopio (con sus relaciones) en el DTO plano
    // que exponemos tanto en el endpoint público como en el del responsable
    private PuntoPublicoResponse convertirADTO(PuntoAcopio punto) {
        PuntoPublicoResponse dto = new PuntoPublicoResponse();
        dto.setId(punto.getId());
        dto.setNombre(punto.getNombre());
        dto.setDescripcion(punto.getDescripcion());
        dto.setTelefono(punto.getTelefono());
        dto.setEmail(punto.getEmail());
        dto.setEstado(punto.getEstado().name());

        // Aquí es donde efectivamente "tocamos" la relación LAZY con Ubicacion.
        // Como estamos dentro de @Transactional, Hibernate puede cargarla
        // sin problema en este momento
        dto.setDireccion(punto.getUbicacion().getDireccion());
        dto.setMunicipio(punto.getUbicacion().getMunicipio());
        dto.setDepartamento(punto.getUbicacion().getDepartamento());
        dto.setLatitud(punto.getUbicacion().getLatitud());
        dto.setLongitud(punto.getUbicacion().getLongitud());

        // Buscamos los horarios de este punto y los convertimos también a DTO
        List<HorarioResponse> horarios = horarioRepository.findAll().stream()
                .filter(h -> h.getPunto().getId().equals(punto.getId()))
                .map(h -> new HorarioResponse(
                        h.getDiaSemana().name(),
                        h.getHoraApertura(),
                        h.getHoraCierre(),
                        h.getCerrado()
                ))
                .toList();
        dto.setHorarios(horarios);

        return dto;
    }
}
package com.puntosacopio.backend.service;

import com.puntosacopio.backend.dto.HorarioRequest;
import com.puntosacopio.backend.dto.HorarioResponse;
import com.puntosacopio.backend.entity.DiaSemana;
import com.puntosacopio.backend.entity.Horario;
import com.puntosacopio.backend.entity.PuntoAcopio;
import com.puntosacopio.backend.repository.HorarioRepository;
import com.puntosacopio.backend.repository.PuntoAcopioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class HorarioService {

    private final HorarioRepository horarioRepository;
    private final PuntoAcopioRepository puntoAcopioRepository;

    public HorarioService(HorarioRepository horarioRepository,
                           PuntoAcopioRepository puntoAcopioRepository) {
        this.horarioRepository = horarioRepository;
        this.puntoAcopioRepository = puntoAcopioRepository;
    }

    // Lista todos los horarios del punto del responsable autenticado
    @Transactional(readOnly = true)
    public List<HorarioResponse> listarMisHorarios(Long usuarioId) {
        PuntoAcopio punto = buscarPuntoDelResponsable(usuarioId);

        return horarioRepository.findAll().stream()
                .filter(h -> h.getPunto().getId().equals(punto.getId()))
                .map(this::convertirADTO)
                .toList();
    }

    // Crea o actualiza el horario de UN día específico.
    // Como la BD tiene UNIQUE(punto_id, dia_semana), este método decide
    // automáticamente si debe insertar uno nuevo o actualizar el existente,
    // así el responsable no tiene que preocuparse por saber si ya existía
    @Transactional
    public HorarioResponse guardarHorario(Long usuarioId, HorarioRequest request) {
        PuntoAcopio punto = buscarPuntoDelResponsable(usuarioId);

        // Convertimos el String recibido (ej: "LUNES") al enum de Java.
        // Si el texto no coincide con ningún valor del enum, esto lanza
        // automáticamente una IllegalArgumentException
        DiaSemana dia;
        try {
            dia = DiaSemana.valueOf(request.getDiaSemana().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Día de la semana inválido: " + request.getDiaSemana());
        }

        // Buscamos si ya existe un horario para este punto + este día
        Optional<Horario> existente = horarioRepository.findAll().stream()
                .filter(h -> h.getPunto().getId().equals(punto.getId()) && h.getDiaSemana() == dia)
                .findFirst();

        // Si existe, lo reutilizamos (UPDATE); si no, creamos uno nuevo (INSERT)
        Horario horario = existente.orElseGet(Horario::new);
        horario.setPunto(punto);
        horario.setDiaSemana(dia);
        horario.setHoraApertura(request.getHoraApertura());
        horario.setHoraCierre(request.getHoraCierre());
        horario.setCerrado(request.getCerrado() != null ? request.getCerrado() : false);

        horario = horarioRepository.save(horario);
        return convertirADTO(horario);
    }

    // Elimina el horario de un día específico (por ejemplo, si el responsable
    // se equivocó y quiere quitar un día que había configurado)
    @Transactional
    public void eliminarHorario(Long usuarioId, Long horarioId) {
        PuntoAcopio punto = buscarPuntoDelResponsable(usuarioId);

        Horario horario = horarioRepository.findById(horarioId)
                .orElseThrow(() -> new RuntimeException("Horario no encontrado"));

        // Verificación de seguridad importante: confirmamos que el horario
        // que se quiere borrar realmente pertenece al punto de ESTE responsable,
        // para que nadie pueda borrar horarios de otro punto solo adivinando el id
        if (!horario.getPunto().getId().equals(punto.getId())) {
            throw new RuntimeException("No tienes permiso para eliminar este horario");
        }

        horarioRepository.delete(horario);
    }

    // --- Métodos privados reutilizados ---

    private PuntoAcopio buscarPuntoDelResponsable(Long usuarioId) {
        return puntoAcopioRepository.findAll().stream()
                .filter(p -> p.getResponsable().getId().equals(usuarioId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Aún no has registrado tu punto de acopio"));
    }

    private HorarioResponse convertirADTO(Horario horario) {
        return new HorarioResponse(
                horario.getDiaSemana().name(),
                horario.getHoraApertura(),
                horario.getHoraCierre(),
                horario.getCerrado()
        );
    }
}
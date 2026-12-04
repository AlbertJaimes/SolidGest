package com.puntosacopio.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.puntosacopio.backend.entity.Horario;

public interface HorarioRepository extends JpaRepository<Horario, Long> {
}
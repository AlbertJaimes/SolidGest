package com.puntosacopio.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.puntosacopio.backend.entity.Necesidad;

public interface NecesidadRepository extends JpaRepository<Necesidad, Long> {
}
package com.puntosacopio.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.puntosacopio.backend.entity.PuntoAcopio;

public interface PuntoAcopioRepository extends JpaRepository<PuntoAcopio, Long> {
}
package com.puntosacopio.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.puntosacopio.backend.entity.SolicitudRegistro;

public interface SolicitudRegistroRepository extends JpaRepository<SolicitudRegistro, Long> {
}
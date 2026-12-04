package com.puntosacopio.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.puntosacopio.backend.entity.Historial;

public interface HistorialRepository extends JpaRepository<Historial, Long> {
}
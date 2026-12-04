package com.puntosacopio.backend.repository;


import org.springframework.data.jpa.repository.JpaRepository;

import com.puntosacopio.backend.entity.MovimientoInventario;

public interface MovimientoInventarioRepository extends JpaRepository<MovimientoInventario, Long> {
}
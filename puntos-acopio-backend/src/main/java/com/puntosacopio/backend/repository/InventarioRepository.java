package com.puntosacopio.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.puntosacopio.backend.entity.Inventario;

public interface InventarioRepository extends JpaRepository<Inventario, Long> {
}
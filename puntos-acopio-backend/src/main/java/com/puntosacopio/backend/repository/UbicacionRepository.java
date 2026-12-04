package com.puntosacopio.backend.repository;


import org.springframework.data.jpa.repository.JpaRepository;

import com.puntosacopio.backend.entity.Ubicacion;

public interface UbicacionRepository extends JpaRepository<Ubicacion, Long> {
}
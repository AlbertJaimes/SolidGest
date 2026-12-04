package com.puntosacopio.backend.repository;


import org.springframework.data.jpa.repository.JpaRepository;

import com.puntosacopio.backend.entity.UnidadMedida;

public interface UnidadMedidaRepository extends JpaRepository<UnidadMedida, Long> {
}
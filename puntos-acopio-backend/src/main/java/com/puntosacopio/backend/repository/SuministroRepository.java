package com.puntosacopio.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.puntosacopio.backend.entity.Suministro;

public interface SuministroRepository extends JpaRepository<Suministro, Long> {
}
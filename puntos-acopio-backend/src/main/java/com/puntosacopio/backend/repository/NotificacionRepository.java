package com.puntosacopio.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.puntosacopio.backend.entity.Notificacion;

public interface NotificacionRepository extends JpaRepository<Notificacion, Long> {
}
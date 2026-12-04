package com.puntosacopio.backend.repository;


import org.springframework.data.jpa.repository.JpaRepository;

import com.puntosacopio.backend.entity.Organizacion;

// JpaRepository<Organizacion, Long>:
//   - Organizacion = la entidad que maneja este repositorio
//   - Long = el tipo de dato de su clave primaria (id)
// Al extender esta interfaz, Spring genera automáticamente los métodos
// findAll(), findById(), save(), deleteById(), etc. sin que tengamos que escribirlos
public interface OrganizacionRepository extends JpaRepository<Organizacion, Long> {
}
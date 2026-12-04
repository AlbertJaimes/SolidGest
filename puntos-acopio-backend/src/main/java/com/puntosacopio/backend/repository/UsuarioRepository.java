package com.puntosacopio.backend.repository;


import org.springframework.data.jpa.repository.JpaRepository;

import com.puntosacopio.backend.entity.Usuario;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // Spring Data JPA interpreta el nombre del método y genera automáticamente
    // la consulta equivalente a: SELECT * FROM usuario WHERE email = ?
    // Devuelve Optional<Usuario> en vez de Usuario directo, porque el usuario
    // podría no existir, y así evitamos un posible NullPointerException:
    // obligamos a quien use este método a manejar explícitamente el caso "no encontrado"
    Optional<Usuario> findByEmail(String email);
}
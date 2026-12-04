package com.puntosacopio.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

// @Configuration: le dice a Spring que esta clase define "beans"
// (objetos que Spring va a crear una sola vez y reutilizar en toda la app)
@Configuration
public class PasswordConfig {

    // @Bean: registra este método como una "fábrica" de un objeto que
    // Spring va a poder inyectar automáticamente en cualquier otra clase
    // que lo necesite (por ejemplo, en el servicio de registro y en el login)
    @Bean
    public PasswordEncoder passwordEncoder() {
        // BCrypt es el algoritmo estándar recomendado para contraseñas:
        // - Genera un "salt" (valor aleatorio) distinto en cada encriptación,
        //   así que la misma contraseña nunca produce el mismo hash dos veces
        // - Es deliberadamente lento, lo que dificulta ataques de fuerza bruta
        // - Es el mismo algoritmo que menciona tu documento en la sección 18
        return new BCryptPasswordEncoder();
    }
}
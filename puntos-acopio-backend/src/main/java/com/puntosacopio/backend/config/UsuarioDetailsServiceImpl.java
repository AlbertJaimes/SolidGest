package com.puntosacopio.backend.config;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.puntosacopio.backend.entity.Usuario;
import com.puntosacopio.backend.repository.UsuarioRepository;

// @Service: le dice a Spring que esta clase es un componente de lógica de negocio
// y que debe crear una instancia de ella automáticamente (un "bean") para poder
// inyectarla donde se necesite (por ejemplo, en la configuración de seguridad)
@Service
public class UsuarioDetailsServiceImpl implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    // Inyección por constructor, igual que hicimos en TestController
    public UsuarioDetailsServiceImpl(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    // Este es el ÚNICO método que exige la interfaz UserDetailsService.
    // Spring Security lo llama automáticamente cada vez que alguien intenta
    // iniciar sesión, pasándole lo que el usuario escribió como "username"
    // (en nuestro caso, será el email)
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

        // Buscamos el usuario en la BD por email.
        // findByEmail() todavía no existe en tu UsuarioRepository — lo vamos a
        // agregar en el siguiente bloque de código, justo después de esta clase
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "No existe un usuario con el email: " + email));

        // Envolvemos el Usuario real en nuestro UsuarioPrincipal,
        // que es lo que Spring Security entiende y sabe manejar
        return new UsuarioPrincipal(usuario);
    }
}
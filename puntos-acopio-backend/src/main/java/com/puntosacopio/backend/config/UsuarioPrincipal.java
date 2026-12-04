package com.puntosacopio.backend.config;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.puntosacopio.backend.entity.EstadoUsuario;
import com.puntosacopio.backend.entity.Usuario;

import java.util.Collection;
import java.util.List;

// UserDetails es la interfaz que Spring Security espera para representar
// "un usuario autenticable". Nuestra clase Usuario no puede implementarla
// directamente sin ensuciar la entidad con métodos que no tienen que ver
// con la base de datos, así que creamos esta clase "envoltorio" (wrapper)
// que contiene el Usuario real adentro.
public class UsuarioPrincipal implements UserDetails {

    // Guardamos el Usuario original para poder acceder a sus datos reales
    // (id, nombre, rol, etc.) desde cualquier parte del código donde
    // inyectemos el usuario autenticado
    private final Usuario usuario;

    public UsuarioPrincipal(Usuario usuario) {
        this.usuario = usuario;
    }

    // Getter propio (no exigido por la interfaz) para poder recuperar
    // el Usuario completo desde el token/autenticación cuando lo necesitemos
    public Usuario getUsuario() {
        return usuario;
    }

    // getAuthorities(): le dice a Spring Security qué "permisos" tiene este usuario.
    // Aquí usamos el rol (ADMINISTRADOR o RESPONSABLE) como el único permiso.
    // El prefijo "ROLE_" es una convención OBLIGATORIA de Spring Security
    // para que después podamos usar hasRole("ADMINISTRADOR") en vez de
    // tener que escribir hasAuthority("ROLE_ADMINISTRADOR") cada vez.
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + usuario.getRol().name()));
    }

    // Spring Security usa este método internamente para comparar la contraseña
    // ingresada (ya encriptada con BCrypt en el login) contra este valor
    @Override
    public String getPassword() {
        return usuario.getPassword();
    }

    // Spring Security usa el "username" como identificador único de login.
    // En nuestro caso, el identificador de login es el EMAIL, no un campo "username" real
    @Override
    public String getUsername() {
        return usuario.getEmail();
    }

    // Los siguientes 4 métodos son "banderas" que exige la interfaz UserDetails
    // para controlar distintos motivos por los que una cuenta podría estar bloqueada.
    // Nosotros solo usamos isEnabled() de forma real; los otros 3 los dejamos
    // siempre en "true" porque tu sistema no maneja expiración de cuenta,
    // expiración de credenciales, ni bloqueo temporal — solo el estado ACTIVO/PENDIENTE/SUSPENDIDO

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    // Esta es la validación real e importante para tu negocio:
    // un usuario solo puede "iniciar sesión" (estar habilitado) si su estado es ACTIVO.
    // Si está PENDIENTE (esperando aprobación) o SUSPENDIDO, Spring Security
    // rechazará el login automáticamente con un mensaje claro de "cuenta deshabilitada"
    @Override
    public boolean isEnabled() {
        return usuario.getEstado() == EstadoUsuario.ACTIVO;
    }
}

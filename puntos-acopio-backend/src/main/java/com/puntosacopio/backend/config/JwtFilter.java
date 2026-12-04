package com.puntosacopio.backend.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

// OncePerRequestFilter garantiza que este filtro se ejecute UNA sola vez
// por cada petición HTTP, sin importar cuántas veces internamente Spring
// reenvíe o procese esa misma petición (evita ejecuciones duplicadas)
@Component
public class JwtFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UsuarioDetailsServiceImpl usuarioDetailsService;

    public JwtFilter(JwtUtil jwtUtil, UsuarioDetailsServiceImpl usuarioDetailsService) {
        this.jwtUtil = jwtUtil;
        this.usuarioDetailsService = usuarioDetailsService;
    }

    // Este método se ejecuta automáticamente en CADA petición HTTP que llega al backend
    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                     @NonNull HttpServletResponse response,
                                     @NonNull FilterChain filterChain)
            throws ServletException, IOException {

        // El token viaja en el header HTTP "Authorization", con el formato:
        // Authorization: Bearer eyJhbGciOiJIUzI1NiJ9.......
        final String authHeader = request.getHeader("Authorization");

        // Si no hay header, o no empieza con "Bearer ", simplemente dejamos
        // pasar la petición sin autenticar a nadie (será el SecurityConfig
        // el que decida si esa ruta requiere autenticación o no)
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response); // Continúa la cadena de filtros normalmente
            return;
        }

        // Quitamos el prefijo "Bearer " (7 caracteres) para quedarnos solo con el token puro
        final String token = authHeader.substring(7);

        String email;
        try {
            email = jwtUtil.extraerEmail(token);
        } catch (Exception e) {
            // Si el token está mal formado, expiró de forma inválida, o fue manipulado,
            // extraerEmail() lanza una excepción. En ese caso, simplemente no autenticamos
            // a nadie y dejamos que la petición siga (terminará siendo rechazada más adelante
            // por el SecurityConfig si la ruta requería autenticación)
            filterChain.doFilter(request, response);
            return;
        }

        // SecurityContextHolder.getContext().getAuthentication() == null:
        // solo intentamos autenticar si TODAVÍA no hay nadie autenticado en este contexto
        // (evita procesar el token dos veces si por alguna razón el filtro se llamara más de una vez)
        if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {

            UserDetails userDetails = usuarioDetailsService.loadUserByUsername(email);

            // Verificamos que el token sea válido (coincide el email y no expiró)
            if (jwtUtil.esTokenValido(token, userDetails.getUsername())) {

                // Creamos el objeto de autenticación que Spring Security entiende.
                // El segundo parámetro (credentials) va en null porque ya no necesitamos
                // la contraseña — la autenticación ya fue validada por el token, no por
                // usuario/contraseña en esta petición
                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities() // Aquí van los roles (ROLE_ADMINISTRADOR, etc.)
                        );

                authToken.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                );

                // Guardamos la autenticación en el contexto de seguridad de Spring
                // para ESTA petición específica. A partir de aquí, el resto del código
                // (controllers, @PreAuthorize, etc.) ya sabe quién es el usuario autenticado
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        // Dejamos que la petición continúe su camino normal hacia el controller correspondiente
        filterChain.doFilter(request, response);
    }
}
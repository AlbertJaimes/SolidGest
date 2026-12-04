package com.puntosacopio.backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Configuration
public class SecurityConfig {

    private final UsuarioDetailsServiceImpl usuarioDetailsService;
    private final PasswordEncoder passwordEncoder;
    private final JwtFilter jwtFilter;

    @Value("${app.cors.allowed-origins}")
    private String origenesPermitidos;

    // Inyectamos las 3 piezas que ya construimos en los pasos anteriores
    public SecurityConfig(UsuarioDetailsServiceImpl usuarioDetailsService,
                           PasswordEncoder passwordEncoder,
                           JwtFilter jwtFilter) {
        this.usuarioDetailsService = usuarioDetailsService;
        this.passwordEncoder = passwordEncoder;
        this.jwtFilter = jwtFilter;
    }

    // DaoAuthenticationProvider: es la pieza de Spring Security que sabe
    // CÓMO autenticar usando nuestra base de datos: le decimos que use
    // nuestro UsuarioDetailsServiceImpl para buscar al usuario, y nuestro
    // BCryptPasswordEncoder para comparar la contraseña
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(usuarioDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    // AuthenticationManager: es el objeto que realmente vamos a usar dentro
    // de AuthService para validar credenciales (aunque en nuestro caso,
    // como armamos el login "a mano" comparando con passwordEncoder.matches(),
    // no lo usamos directamente ahí — pero Spring Security lo exige como
    // parte de su configuración estándar, y es buena práctica tenerlo listo
    // por si más adelante lo necesitas, por ejemplo con OAuth2)
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
	        // Conecta la configuración CORS que acabamos de definir arriba.
	        // Sin esta línea, el @Bean que creamos no se aplica realmente
	        .cors(cors -> cors.configurationSource(corsConfigurationSource()))
	        .csrf(AbstractHttpConfigurer::disable)
	        // ... el resto del método sigue exactamente igual
        	
            // Desactivamos CSRF porque es una protección pensada para apps
            // que usan sesiones con cookies. Nosotros usamos JWT sin estado
            // (stateless), así que CSRF no aplica aquí
            .csrf(AbstractHttpConfigurer::disable)

            // SessionCreationPolicy.STATELESS: le decimos a Spring Security
            // que NO cree ni use sesiones HTTP. Cada petición debe traer su
            // propio token JWT; el servidor no "recuerda" quién inició sesión
            // entre una petición y otra (a diferencia de una app tradicional
            // con sesión de servidor)
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            .authorizeHttpRequests(auth -> auth
            // prueba **///
            	.requestMatchers("/api/test/perfil").authenticated() // Esta SÍ exige token válido
            	.requestMatchers("/api/test/**").permitAll()          // El resto de /api/test sigue público
            // prueba **//	
            	
            	.requestMatchers("/api/catalogo/**").permitAll()
            	
            	.requestMatchers("/api/puntos/**").permitAll()
                // Rutas completamente públicas: cualquiera puede acceder sin token
                .requestMatchers("/api/auth/login", "/api/registro").permitAll()
                
                .requestMatchers("/error").permitAll()

                // TEMPORAL: dejamos el TestController público mientras seguimos
                // construyendo el sistema. Lo vamos a quitar más adelante,
                // cuando el TestController mismo se elimine del proyecto
                .requestMatchers("/api/test/**").permitAll()

                // Rutas exclusivas para ADMINISTRADOR
                // (Spring Security ya sabe interpretar "ADMINISTRADOR" sin el
                // prefijo "ROLE_" gracias a cómo armamos getAuthorities() en UsuarioPrincipal)
                .requestMatchers("/api/admin/**").hasRole("ADMINISTRADOR")

                // Rutas exclusivas para RESPONSABLE
                .requestMatchers("/api/responsable/**").hasRole("RESPONSABLE")

                // Cualquier otra ruta no listada arriba: requiere estar autenticado,
                // sin importar el rol específico
                .anyRequest().authenticated()
            )

            // Le decimos a Spring Security que use nuestro proveedor de autenticación
            .authenticationProvider(authenticationProvider())

            // Registramos nuestro JwtFilter para que se ejecute ANTES del filtro
            // estándar de Spring Security (UsernamePasswordAuthenticationFilter).
            // Así, cuando llegue una petición, primero revisamos si trae un JWT válido
            // y autenticamos con eso, antes de que Spring intente cualquier otro método
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        
        

        return http.build();
    }
    

 // Agregar este nuevo @Bean dentro de la clase SecurityConfig:

 // Define qué orígenes (dominios/puertos) tienen permiso de hacerle
 // peticiones a este backend desde el navegador. Sin esto, el navegador
 // bloquea automáticamente cualquier fetch() que venga de un origen
 // distinto al del backend mismo (protección CORS estándar)
	 @Bean
	 public CorsConfigurationSource corsConfigurationSource() {
	     CorsConfiguration configuracion = new CorsConfiguration();
	
	     // En local: Live Server. En Render, CORS_ORIGINS puede ampliar la lista.
	     // El sitio publicado se permite siempre, aunque la variable no esté definida.
	     List<String> origenes = new ArrayList<>(Arrays.stream(origenesPermitidos.split(","))
	             .map(String::trim)
	             .filter(origen -> !origen.isEmpty())
	             .toList());
	     String sitioPublicado = "https://solidgest.onrender.com";
	     if (!origenes.contains(sitioPublicado)) {
	         origenes.add(sitioPublicado);
	     }
	     configuracion.setAllowedOrigins(origenes);
	
	     // Métodos HTTP permitidos desde el frontend
	     configuracion.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
	
	     // Headers permitidos en las peticiones (necesitamos "Authorization"
	     // para que el navegador pueda enviar el token JWT, y "Content-Type"
	     // para el JSON del body)
	     configuracion.setAllowedHeaders(List.of("Authorization", "Content-Type"));
	
	     // Permite que el navegador envíe credenciales (en nuestro caso, el
	     // header Authorization con el JWT) en las peticiones cross-origin
	     configuracion.setAllowCredentials(true);
	
	     UrlBasedCorsConfigurationSource fuente = new UrlBasedCorsConfigurationSource();
	     fuente.registerCorsConfiguration("/**", configuracion); // aplica a TODAS las rutas
	     return fuente;
	 }
}
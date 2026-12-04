package com.puntosacopio.backend.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.function.Function;

// @Component: le dice a Spring que cree una instancia única de esta clase
// y la tenga disponible para inyectarla donde se necesite (login, filtro JWT, etc.)
@Component
public class JwtUtil {

    // @Value: Spring inyecta aquí el valor que pusimos en application.properties,
    // en vez de tenerlo escrito directamente en el código (hardcodeado)
    @Value("${jwt.secret}")
    private String secretKey;

    @Value("${jwt.expiration}")
    private long expirationMs;

    // Convierte el String de la clave secreta en un objeto SecretKey,
    // que es lo que la librería jjwt necesita para firmar y verificar tokens
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secretKey.getBytes());
    }

    // ============================================
    // GENERAR UN TOKEN (se usa al hacer login exitoso)
    // ============================================
    // Recibe el email del usuario (que usamos como identificador de login)
    // y el rol, para poder incluirlo dentro del token
    public String generarToken(String email, String rol) {
        Date ahora = new Date();
        Date expiracion = new Date(ahora.getTime() + expirationMs);

        return Jwts.builder()
                .subject(email) // "subject" = a quién pertenece el token (el email)
                .claim("rol", rol) // "claim" = dato extra que guardamos dentro del token
                .issuedAt(ahora) // Fecha de creación del token
                .expiration(expiracion) // Fecha en la que deja de ser válido
                .signWith(getSigningKey()) // Firma el token con nuestra clave secreta
                                            // (esto es lo que evita que alguien pueda
                                            // fabricar un token falso sin conocer la clave)
                .compact(); // Genera el String final del token
    }

    // ============================================
    // EXTRAER DATOS DE UN TOKEN YA EXISTENTE
    // ============================================

    // Método genérico: recibe una "función extractora" y la aplica sobre los claims
    // (esto evita repetir código para extraer email, rol, fecha de expiración, etc.)
    private <T> T extraerClaim(String token, Function<Claims, T> resolver) {
        Claims claims = Jwts.parser()
                .verifyWith(getSigningKey()) // Verifica que el token esté firmado
                                              // correctamente con NUESTRA clave secreta
                                              // (si alguien lo modificó o lo firmó con otra
                                              // clave, esto lanza una excepción automáticamente)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        return resolver.apply(claims);
    }

    // Extrae el email (subject) del token
    public String extraerEmail(String token) {
        return extraerClaim(token, Claims::getSubject);
    }

    // Extrae el rol guardado dentro del token
    public String extraerRol(String token) {
        return extraerClaim(token, claims -> claims.get("rol", String.class));
    }

    // Extrae la fecha de expiración
    private Date extraerExpiracion(String token) {
        return extraerClaim(token, Claims::getExpiration);
    }

    // ============================================
    // VALIDAR UN TOKEN
    // ============================================
    // Comprueba dos cosas: que el email del token coincida con el usuario esperado,
    // y que el token no haya expirado todavía
    public boolean esTokenValido(String token, String emailEsperado) {
        final String email = extraerEmail(token);
        return email.equals(emailEsperado) && !tokenExpirado(token);
    }

    private boolean tokenExpirado(String token) {
        return extraerExpiracion(token).before(new Date());
    }
}
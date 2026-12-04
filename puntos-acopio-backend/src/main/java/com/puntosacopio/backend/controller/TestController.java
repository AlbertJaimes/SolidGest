package com.puntosacopio.backend.controller;

import org.springframework.web.bind.annotation.*;

import com.puntosacopio.backend.entity.CategoriaSuministro;
import com.puntosacopio.backend.entity.Horario;
import com.puntosacopio.backend.entity.PuntoAcopio;
import com.puntosacopio.backend.entity.UnidadMedida;
import com.puntosacopio.backend.entity.Usuario;
import com.puntosacopio.backend.repository.CategoriaSuministroRepository;
import com.puntosacopio.backend.repository.HorarioRepository;
import com.puntosacopio.backend.repository.PuntoAcopioRepository;
import com.puntosacopio.backend.repository.UnidadMedidaRepository;
import com.puntosacopio.backend.repository.UsuarioRepository;

import java.util.List;

@RestController
@RequestMapping("/api/test")
public class TestController {

    private final UsuarioRepository usuarioRepository;
    private final PuntoAcopioRepository puntoAcopioRepository;
    private final UnidadMedidaRepository unidadMedidaRepository;
    private final CategoriaSuministroRepository categoriaSuministroRepository;
    private final HorarioRepository horarioRepository;

    public TestController(UsuarioRepository usuarioRepository,
    					PuntoAcopioRepository puntoAcopioRepository,
    					UnidadMedidaRepository unidadMedidaRepository,
    					CategoriaSuministroRepository categoriaSuministroRepository,
    					HorarioRepository horarioRepository) {
        this.usuarioRepository = usuarioRepository;
        this.puntoAcopioRepository = puntoAcopioRepository;
        this.unidadMedidaRepository = unidadMedidaRepository;
        this.categoriaSuministroRepository= categoriaSuministroRepository;
        this.horarioRepository = horarioRepository;
    }

    @GetMapping("/usuarios")
    public List<Usuario> listarUsuarios() {
        return usuarioRepository.findAll();
    }
    
    @GetMapping("/puntos")
    public List<PuntoAcopio> listarPuntos(){
    	return puntoAcopioRepository.findAll();
    }
    
    
    @GetMapping("/unidades")
    public List<UnidadMedida> listarUnidades() {
        return unidadMedidaRepository.findAll();
    }

    @GetMapping("/categorias")
    public List<CategoriaSuministro> listarCategorias() {
        return categoriaSuministroRepository.findAll();
    }

    @GetMapping("/horarios")
    public List<Horario> listarHorarios() {
        return horarioRepository.findAll();
    }
    
 // Agrega este método al TestController, junto a los demás endpoints
    @GetMapping("/perfil")
    public String verPerfil(org.springframework.security.core.Authentication authentication) {
        // Authentication: Spring Security inyecta automáticamente aquí
        // el usuario autenticado por el JwtFilter (si el token era válido)
        return "Autenticado como: " + authentication.getName()
                + " | Roles: " + authentication.getAuthorities();
    }
    
    
}
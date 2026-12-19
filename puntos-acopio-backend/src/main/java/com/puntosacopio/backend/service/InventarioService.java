package com.puntosacopio.backend.service;

import com.puntosacopio.backend.dto.InventarioResponse;
import com.puntosacopio.backend.dto.MovimientoRequest;
import com.puntosacopio.backend.dto.MovimientoResponse;
import com.puntosacopio.backend.entity.*;
import com.puntosacopio.backend.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import com.puntosacopio.backend.util.FechaHora;
import java.util.List;

@Service
public class InventarioService {

    private final InventarioRepository inventarioRepository;
    private final MovimientoInventarioRepository movimientoRepository;
    private final PresentacionSuministroRepository presentacionRepository;
    private final PuntoAcopioRepository puntoAcopioRepository;
    private final UsuarioRepository usuarioRepository;

    public InventarioService(InventarioRepository inventarioRepository,
                              MovimientoInventarioRepository movimientoRepository,
                              PresentacionSuministroRepository presentacionRepository,
                              PuntoAcopioRepository puntoAcopioRepository,
                              UsuarioRepository usuarioRepository) {
        this.inventarioRepository = inventarioRepository;
        this.movimientoRepository = movimientoRepository;
        this.presentacionRepository = presentacionRepository;
        this.puntoAcopioRepository = puntoAcopioRepository;
        this.usuarioRepository = usuarioRepository;
    }

    // Lista el inventario completo del punto del responsable autenticado
    @Transactional(readOnly = true)
    public List<InventarioResponse> listarMiInventario(Long usuarioId) {
        PuntoAcopio punto = buscarPuntoDelResponsable(usuarioId);

        return inventarioRepository.findAll().stream()
                .filter(i -> i.getPunto().getId().equals(punto.getId()))
                .map(this::convertirADTO)
                .toList();
    }

    // ============================================
    // EL MÉTODO CLAVE: registrar un movimiento y recalcular el inventario
    // ============================================
    @Transactional
    public InventarioResponse registrarMovimiento(Long usuarioId, MovimientoRequest request) {

        PuntoAcopio punto = buscarPuntoDelResponsable(usuarioId);

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        PresentacionSuministro presentacion = presentacionRepository.findById(request.getPresentacionId())
                .orElseThrow(() -> new RuntimeException("Presentación no encontrada"));

        // Convertimos el String del request al enum de Java
        if (request.getTipo() == null || request.getTipo().isBlank()) {
            throw new RuntimeException("Debes indicar el tipo de movimiento");
        }
        TipoMovimiento tipo;
        try {
            tipo = TipoMovimiento.valueOf(request.getTipo().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Tipo de movimiento inválido: " + request.getTipo());
        }

        if (request.getCantidad() == null) {
            throw new RuntimeException("La cantidad debe ser un valor positivo");
        }
        if (tipo == TipoMovimiento.AJUSTE) {
            if (request.getCantidad().compareTo(BigDecimal.ZERO) < 0) {
                throw new RuntimeException("La cantidad de un ajuste no puede ser negativa");
            }
        } else if (request.getCantidad().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("La cantidad debe ser mayor que cero");
        }

        // Buscamos si ya existe un registro de Inventario para este punto + presentación.
        // Si no existe, es la primera vez que se maneja este suministro en este punto,
        // así que creamos el registro arrancando en cero
        Inventario inventario = inventarioRepository.findAll().stream()
                .filter(i -> i.getPunto().getId().equals(punto.getId())
                        && i.getPresentacion().getId().equals(presentacion.getId()))
                .findFirst()
                .orElseGet(() -> {
                    Inventario nuevo = new Inventario();
                    nuevo.setPunto(punto);
                    nuevo.setPresentacion(presentacion);
                    nuevo.setCantidad(BigDecimal.ZERO);
                    nuevo.setCantidadBase(BigDecimal.ZERO);
                    nuevo.setFechaCreacion(FechaHora.ahoraUtc());
                    return nuevo;
                });

        // ============================================
        // Aquí calculamos la NUEVA cantidad total del inventario,
        // según el tipo de movimiento:
        // - ENTRADA: se SUMA a lo que ya había (llegó una donación)
        // - SALIDA: se RESTA de lo que ya había (se entregó ayuda)
        // - AJUSTE: REEMPLAZA el valor actual (corrección manual directa,
        //           ej: "en realidad hay 8, no 10, hubo un error de conteo")
        // ============================================
        BigDecimal cantidadAnterior = inventario.getCantidad();
        BigDecimal nuevaCantidad;

        switch (tipo) {
            case ENTRADA -> nuevaCantidad = cantidadAnterior.add(request.getCantidad());
            case SALIDA -> {
                nuevaCantidad = cantidadAnterior.subtract(request.getCantidad());
                // Validación de negocio importante: no se puede entregar
                // más de lo que hay disponible en el punto
                if (nuevaCantidad.compareTo(BigDecimal.ZERO) < 0) {
                    throw new RuntimeException(
                            "No hay suficiente inventario disponible. Cantidad actual: " + cantidadAnterior);
                }
            }
            case AJUSTE -> nuevaCantidad = request.getCantidad(); // reemplazo directo
            default -> throw new RuntimeException("Tipo de movimiento no soportado");
        }

        // ============================================
        // AQUÍ ESTÁ LA CONVERSIÓN: multiplicamos la cantidad (en unidad de
        // la presentación, ej: "garrafas") por el factor_conversion de esa
        // presentación, para obtener el equivalente en la unidad BASE del
        // suministro (ej: litros). Esto es exactamente el ejemplo de tu
        // documento: 2 garrafas × 5 (factor) = 10 L
        // ============================================
        BigDecimal nuevaCantidadBase = nuevaCantidad.multiply(presentacion.getFactorConversion());

        inventario.setCantidad(nuevaCantidad);
        inventario.setCantidadBase(nuevaCantidadBase);
        inventario.setFechaActualizacion(FechaHora.ahoraUtc());
        inventario = inventarioRepository.save(inventario);

        // Registramos el movimiento como un hecho histórico e inmutable.
        // Guardamos la cantidad DEL MOVIMIENTO (el delta), no el total acumulado,
        // porque el historial debe reflejar "qué pasó en ese momento", no el
        // estado final (eso ya lo tiene el registro de Inventario)
        MovimientoInventario movimiento = new MovimientoInventario();
        movimiento.setInventario(inventario);
        movimiento.setUsuario(usuario);
        movimiento.setTipo(tipo);
        movimiento.setCantidad(request.getCantidad());
        movimiento.setCantidadBase(request.getCantidad().multiply(presentacion.getFactorConversion()));
        movimiento.setMotivo(request.getMotivo());
        movimiento.setObservacion(request.getObservacion());
        movimiento.setFechaMovimiento(FechaHora.ahoraUtc());
        movimientoRepository.save(movimiento);

        return convertirADTO(inventario);
    }

    // Historial de movimientos del punto del responsable, más recientes primero
    @Transactional(readOnly = true)
    public List<MovimientoResponse> listarMisMovimientos(Long usuarioId) {
        PuntoAcopio punto = buscarPuntoDelResponsable(usuarioId);

        return movimientoRepository.findAll().stream()
                .filter(m -> m.getInventario().getPunto().getId().equals(punto.getId()))
                .sorted((a, b) -> b.getFechaMovimiento().compareTo(a.getFechaMovimiento())) // más reciente primero
                .map(m -> new MovimientoResponse(
                        m.getId(),
                        m.getInventario().getPresentacion().getNombre(),
                        m.getTipo().name(),
                        m.getCantidad(),
                        m.getCantidadBase(),
                        m.getMotivo(),
                        m.getObservacion(),
                        m.getUsuario().getNombre() + " " + m.getUsuario().getApellido(),
                        m.getFechaMovimiento()
                ))
                .toList();
    }

    // --- Métodos privados reutilizados ---

    private PuntoAcopio buscarPuntoDelResponsable(Long usuarioId) {
        return puntoAcopioRepository.findAll().stream()
                .filter(p -> p.getResponsable().getId().equals(usuarioId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Aún no has registrado tu punto de acopio"));
    }

    private InventarioResponse convertirADTO(Inventario inventario) {
        InventarioResponse dto = new InventarioResponse();
        dto.setId(inventario.getId());
        dto.setPresentacionId(inventario.getPresentacion().getId());
        dto.setSuministroNombre(inventario.getPresentacion().getSuministro().getNombre());
        dto.setPresentacionNombre(inventario.getPresentacion().getNombre());
        dto.setCantidad(inventario.getCantidad());
        dto.setUnidadPresentacionAbreviatura(inventario.getPresentacion().getUnidad().getAbreviatura());
        dto.setCantidadBase(inventario.getCantidadBase());
        dto.setUnidadBaseAbreviatura(inventario.getPresentacion().getSuministro().getUnidadBase().getAbreviatura());
        return dto;
    }
}
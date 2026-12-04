package com.puntosacopio.backend.service;

import com.puntosacopio.backend.dto.EstadisticasResponse;
import com.puntosacopio.backend.entity.*;
import com.puntosacopio.backend.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

// Ruta: src/main/java/com/puntosacopio/backend/service/EstadisticasService.java
// Calcula las estadísticas globales para el dashboard del administrador.
// Igual que en el resto del proyecto, usamos findAll() + streams: para el
// volumen de datos de un proyecto de grado es suficiente y el código es
// fácil de leer. Si los datos crecieran mucho, cada conteo se pasaría a
// una consulta COUNT/GROUP BY en el repository.
@Service
public class EstadisticasService {

    private final PuntoAcopioRepository puntoRepository;
    private final UsuarioRepository usuarioRepository;
    private final NecesidadRepository necesidadRepository;
    private final SuministroRepository suministroRepository;
    private final SolicitudRegistroRepository solicitudRegistroRepository;
    private final SolicitudSuministroRepository solicitudSuministroRepository;
    private final MovimientoInventarioRepository movimientoRepository;

    public EstadisticasService(PuntoAcopioRepository puntoRepository,
                               UsuarioRepository usuarioRepository,
                               NecesidadRepository necesidadRepository,
                               SuministroRepository suministroRepository,
                               SolicitudRegistroRepository solicitudRegistroRepository,
                               SolicitudSuministroRepository solicitudSuministroRepository,
                               MovimientoInventarioRepository movimientoRepository) {
        this.puntoRepository = puntoRepository;
        this.usuarioRepository = usuarioRepository;
        this.necesidadRepository = necesidadRepository;
        this.suministroRepository = suministroRepository;
        this.solicitudRegistroRepository = solicitudRegistroRepository;
        this.solicitudSuministroRepository = solicitudSuministroRepository;
        this.movimientoRepository = movimientoRepository;
    }

    // readOnly = true: solo leemos, y además mantiene abierta la sesión
    // de Hibernate para poder recorrer relaciones LAZY (necesidad -> punto,
    // presentación -> suministro -> categoría) dentro del método
    @Transactional(readOnly = true)
    public EstadisticasResponse obtener() {
        EstadisticasResponse r = new EstadisticasResponse();

        List<Necesidad> necesidades = necesidadRepository.findAll();
        List<Necesidad> activas = necesidades.stream()
                .filter(n -> n.getEstado() == EstadoNecesidad.ACTIVA)
                .toList();

        // ---- Indicadores ----
        r.setPuntosActivos(puntoRepository.findAll().stream()
                .filter(p -> p.getEstado() == EstadoPunto.ACTIVO).count());
        r.setResponsablesActivos(usuarioRepository.findAll().stream()
                .filter(u -> u.getRol() == RolUsuario.RESPONSABLE && u.getEstado() == EstadoUsuario.ACTIVO).count());
        r.setNecesidadesActivas(activas.size());
        r.setSuministrosCatalogo(suministroRepository.findAll().stream()
                .filter(s -> Boolean.TRUE.equals(s.getActivo())).count());

        List<SolicitudRegistro> regs = solicitudRegistroRepository.findAll();
        List<SolicitudSuministro> sums = solicitudSuministroRepository.findAll();
        r.setSolicitudesRegistroPendientes(regs.stream().filter(s -> s.getEstado() == EstadoSolicitud.PENDIENTE).count());
        r.setSolicitudesSuministroPendientes(sums.stream().filter(s -> s.getEstado() == EstadoSolicitud.PENDIENTE).count());

        // ---- Distribuciones de necesidades ----
        // Prioridad: siempre las 4 claves, en orden de menor a mayor, aunque valgan 0
        Map<String, Long> porPrioridad = new LinkedHashMap<>();
        for (PrioridadNecesidad p : PrioridadNecesidad.values()) porPrioridad.put(p.name(), 0L);
        activas.forEach(n -> porPrioridad.merge(n.getPrioridad().name(), 1L, Long::sum));
        r.setNecesidadesPorPrioridad(porPrioridad);

        r.setNecesidadesPorEstado(contarPorEnum(necesidades, EstadoNecesidad.values(), n -> n.getEstado().name()));

        r.setNecesidadesPorCategoria(topN(activas, n ->
                n.getPresentacion().getSuministro().getCategoria().getNombre(), 8));
        r.setNecesidadesPorPunto(topN(activas, n -> n.getPunto().getNombre(), 5));

        // ---- Solicitudes por estado ----
        r.setSolicitudesRegistroPorEstado(contarPorEnum(regs, EstadoSolicitud.values(), s -> s.getEstado().name()));
        r.setSolicitudesSuministroPorEstado(contarPorEnum(sums, EstadoSolicitud.values(), s -> s.getEstado().name()));

        // ---- Movimientos de inventario de los últimos 6 meses ----
        List<MovimientoInventario> movimientos = movimientoRepository.findAll();
        YearMonth actual = YearMonth.now();
        List<String> etiquetas = new ArrayList<>();
        List<Long> entradas = new ArrayList<>();
        List<Long> salidas = new ArrayList<>();
        Locale es = Locale.forLanguageTag("es-CO");

        for (int i = 5; i >= 0; i--) {
            YearMonth mes = actual.minusMonths(i);
            String nombre = mes.getMonth().getDisplayName(TextStyle.SHORT, es).replace(".", "");
            etiquetas.add(nombre.substring(0, 1).toUpperCase() + nombre.substring(1));
            entradas.add(contarMovimientos(movimientos, mes, TipoMovimiento.ENTRADA));
            salidas.add(contarMovimientos(movimientos, mes, TipoMovimiento.SALIDA));
        }
        r.setMesesEtiquetas(etiquetas);
        r.setEntradasPorMes(entradas);
        r.setSalidasPorMes(salidas);

        return r;
    }

    // Cuenta movimientos de un tipo dentro de un mes calendario
    private long contarMovimientos(List<MovimientoInventario> lista, YearMonth mes, TipoMovimiento tipo) {
        return lista.stream()
                .filter(m -> m.getTipo() == tipo && m.getFechaMovimiento() != null)
                .filter(m -> YearMonth.from(m.getFechaMovimiento()).equals(mes))
                .count();
    }

    // Cuenta elementos agrupándolos por un valor de enum; incluye todos los
    // valores del enum (con 0) para que los gráficos siempre muestren todas las categorías
    private <T> Map<String, Long> contarPorEnum(List<T> lista, Enum<?>[] valores, Function<T, String> clave) {
        Map<String, Long> mapa = new LinkedHashMap<>();
        for (Enum<?> v : valores) mapa.put(v.name(), 0L);
        lista.forEach(x -> mapa.merge(clave.apply(x), 1L, Long::sum));
        return mapa;
    }

    // Agrupa por una clave de texto, ordena de mayor a menor y deja solo los N primeros
    private <T> Map<String, Long> topN(List<T> lista, Function<T, String> clave, int n) {
        return lista.stream()
                .collect(Collectors.groupingBy(clave, Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(n)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue,
                        (a, b) -> a, LinkedHashMap::new));
    }
}

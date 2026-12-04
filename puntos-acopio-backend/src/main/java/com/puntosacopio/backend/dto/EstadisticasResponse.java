package com.puntosacopio.backend.dto;

import java.util.List;
import java.util.Map;

// Ruta: src/main/java/com/puntosacopio/backend/dto/EstadisticasResponse.java
// DTO con TODO lo que necesita el panel de estadísticas del administrador.
// Se arma en una sola consulta para que el frontend no tenga que pedir
// punto por punto (como hacía antes el gráfico único de prioridades).
public class EstadisticasResponse {

    // --- Indicadores (tarjetas numéricas) ---
    private long puntosActivos;
    private long responsablesActivos;
    private long necesidadesActivas;
    private long suministrosCatalogo;
    private long solicitudesRegistroPendientes;
    private long solicitudesSuministroPendientes;

    // --- Distribuciones: etiqueta -> cantidad ---
    // LinkedHashMap para conservar el orden en que se calcularon
    private Map<String, Long> necesidadesPorPrioridad;
    private Map<String, Long> necesidadesPorEstado;
    private Map<String, Long> necesidadesPorCategoria;   // top 8
    private Map<String, Long> necesidadesPorPunto;       // top 5
    private Map<String, Long> solicitudesRegistroPorEstado;
    private Map<String, Long> solicitudesSuministroPorEstado;

    // --- Serie de tiempo: últimos 6 meses (listas de igual tamaño) ---
    private List<String> mesesEtiquetas;
    private List<Long> entradasPorMes;
    private List<Long> salidasPorMes;

    public long getPuntosActivos() { return puntosActivos; }
    public void setPuntosActivos(long v) { this.puntosActivos = v; }
    public long getResponsablesActivos() { return responsablesActivos; }
    public void setResponsablesActivos(long v) { this.responsablesActivos = v; }
    public long getNecesidadesActivas() { return necesidadesActivas; }
    public void setNecesidadesActivas(long v) { this.necesidadesActivas = v; }
    public long getSuministrosCatalogo() { return suministrosCatalogo; }
    public void setSuministrosCatalogo(long v) { this.suministrosCatalogo = v; }
    public long getSolicitudesRegistroPendientes() { return solicitudesRegistroPendientes; }
    public void setSolicitudesRegistroPendientes(long v) { this.solicitudesRegistroPendientes = v; }
    public long getSolicitudesSuministroPendientes() { return solicitudesSuministroPendientes; }
    public void setSolicitudesSuministroPendientes(long v) { this.solicitudesSuministroPendientes = v; }
    public Map<String, Long> getNecesidadesPorPrioridad() { return necesidadesPorPrioridad; }
    public void setNecesidadesPorPrioridad(Map<String, Long> v) { this.necesidadesPorPrioridad = v; }
    public Map<String, Long> getNecesidadesPorEstado() { return necesidadesPorEstado; }
    public void setNecesidadesPorEstado(Map<String, Long> v) { this.necesidadesPorEstado = v; }
    public Map<String, Long> getNecesidadesPorCategoria() { return necesidadesPorCategoria; }
    public void setNecesidadesPorCategoria(Map<String, Long> v) { this.necesidadesPorCategoria = v; }
    public Map<String, Long> getNecesidadesPorPunto() { return necesidadesPorPunto; }
    public void setNecesidadesPorPunto(Map<String, Long> v) { this.necesidadesPorPunto = v; }
    public Map<String, Long> getSolicitudesRegistroPorEstado() { return solicitudesRegistroPorEstado; }
    public void setSolicitudesRegistroPorEstado(Map<String, Long> v) { this.solicitudesRegistroPorEstado = v; }
    public Map<String, Long> getSolicitudesSuministroPorEstado() { return solicitudesSuministroPorEstado; }
    public void setSolicitudesSuministroPorEstado(Map<String, Long> v) { this.solicitudesSuministroPorEstado = v; }
    public List<String> getMesesEtiquetas() { return mesesEtiquetas; }
    public void setMesesEtiquetas(List<String> v) { this.mesesEtiquetas = v; }
    public List<Long> getEntradasPorMes() { return entradasPorMes; }
    public void setEntradasPorMes(List<Long> v) { this.entradasPorMes = v; }
    public List<Long> getSalidasPorMes() { return salidasPorMes; }
    public void setSalidasPorMes(List<Long> v) { this.salidasPorMes = v; }
}

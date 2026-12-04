package com.puntosacopio.backend.dto;

// Lo que el administrador envía al APROBAR una solicitud de suministro.
// A diferencia de SolicitudRegistro (que solo activaba una cuenta ya
// completa), aquí el admin necesita completar datos técnicos que el
// responsable no puede definir (unidad de medida, y opcionalmente
// ajustar nombre/categoría antes de crear el suministro real)
public class AprobarSolicitudSuministroRequest {

    private Long unidadBaseId; // Obligatorio: sin esto no se puede crear el Suministro
    private Long categoriaId;  // Opcional: si el admin quiere cambiar la sugerida por el responsable
    private String nombreFinal; // Opcional: si el admin quiere ajustar el nombre propuesto

    public AprobarSolicitudSuministroRequest() {}

    public Long getUnidadBaseId() { return unidadBaseId; }
    public void setUnidadBaseId(Long unidadBaseId) { this.unidadBaseId = unidadBaseId; }

    public Long getCategoriaId() { return categoriaId; }
    public void setCategoriaId(Long categoriaId) { this.categoriaId = categoriaId; }

    public String getNombreFinal() { return nombreFinal; }
    public void setNombreFinal(String nombreFinal) { this.nombreFinal = nombreFinal; }
}
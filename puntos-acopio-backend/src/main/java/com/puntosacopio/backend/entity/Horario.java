package com.puntosacopio.backend.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.LocalTime; // LocalTime = solo hora (ej: 08:00), sin fecha. Coincide con el tipo TIME de PostgreSQL

@Entity
@Table(name = "horario")
public class Horario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // @ManyToOne: muchos horarios (uno por cada día de la semana) pertenecen a UN mismo punto de acopio
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "punto_id", nullable = false) // Nombre exacto de la FK en tu tabla "horario"
    private PuntoAcopio punto;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "dia_semana", nullable = false, columnDefinition = "dia_semana")
    private DiaSemana diaSemana;

    // Estos dos campos pueden ser NULL en la BD (por eso no llevan nullable = false)
    // porque si "cerrado = true" ese día, no aplica tener horas de apertura/cierre
    @Column(name = "hora_apertura")
    private LocalTime horaApertura;

    @Column(name = "hora_cierre")
    private LocalTime horaCierre;

    @Column(nullable = false)
    private Boolean cerrado = false;

    public Horario() {}

    // --- Getters y Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public PuntoAcopio getPunto() { return punto; }
    public void setPunto(PuntoAcopio punto) { this.punto = punto; }

    public DiaSemana getDiaSemana() { return diaSemana; }
    public void setDiaSemana(DiaSemana diaSemana) { this.diaSemana = diaSemana; }

    public LocalTime getHoraApertura() { return horaApertura; }
    public void setHoraApertura(LocalTime horaApertura) { this.horaApertura = horaApertura; }

    public LocalTime getHoraCierre() { return horaCierre; }
    public void setHoraCierre(LocalTime horaCierre) { this.horaCierre = horaCierre; }

    public Boolean getCerrado() { return cerrado; }
    public void setCerrado(Boolean cerrado) { this.cerrado = cerrado; }
}
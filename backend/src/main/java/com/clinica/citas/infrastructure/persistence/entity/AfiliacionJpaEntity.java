package com.clinica.citas.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "afiliaciones_seguro",
        uniqueConstraints = @UniqueConstraint(name = "uk_afiliacion_paciente_inicio", columnNames = {"paciente_id", "fecha_inicio"}))
public class AfiliacionJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "paciente_id", nullable = false)
    private Long pacienteId;

    // Asociacion de solo lectura para que la base cree la llave foranea (mismo patron que en las citas).
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "paciente_id", insertable = false, updatable = false)
    private PacienteJpaEntity paciente;

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate desde;

    @Column(name = "fecha_fin", nullable = false)
    private LocalDate hasta;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal monto;

    @Column(name = "metodo_pago", nullable = false, length = 40)
    private String metodoPago;

    @Column(name = "fecha_pago", nullable = false)
    private LocalDateTime fechaPago;

    public AfiliacionJpaEntity() {
    }

    public AfiliacionJpaEntity(Long id, Long pacienteId, LocalDate desde, LocalDate hasta, BigDecimal monto,
                               String metodoPago, LocalDateTime fechaPago) {
        this.id = id;
        this.pacienteId = pacienteId;
        this.desde = desde;
        this.hasta = hasta;
        this.monto = monto;
        this.metodoPago = metodoPago;
        this.fechaPago = fechaPago;
    }

    public Long getId() {
        return id;
    }

    public Long getPacienteId() {
        return pacienteId;
    }

    public LocalDate getDesde() {
        return desde;
    }

    public LocalDate getHasta() {
        return hasta;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public String getMetodoPago() {
        return metodoPago;
    }

    public LocalDateTime getFechaPago() {
        return fechaPago;
    }
}

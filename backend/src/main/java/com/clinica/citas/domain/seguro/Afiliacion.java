package com.clinica.citas.domain.seguro;

import com.clinica.citas.domain.pacientes.PacienteId;
import com.clinica.citas.domain.shared.Dinero;
import com.clinica.citas.domain.shared.DomainException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Raiz de agregado: un mes de seguro pagado por un paciente. Va desde {@code desde} hasta {@code hasta}
 * (ambos incluidos). Cada pago mensual crea una afiliacion nueva.
 */
public final class Afiliacion {

    private final AfiliacionId id;
    private final PacienteId pacienteId;
    private final LocalDate desde;
    private final LocalDate hasta;
    private final Dinero monto;
    private final String metodoPago;
    private final LocalDateTime fechaPago;

    private Afiliacion(AfiliacionId id, PacienteId pacienteId, LocalDate desde, LocalDate hasta, Dinero monto,
                       String metodoPago, LocalDateTime fechaPago) {
        this.id = id;
        this.pacienteId = pacienteId;
        this.desde = desde;
        this.hasta = hasta;
        this.monto = monto;
        this.metodoPago = metodoPago;
        this.fechaPago = fechaPago;
    }

    /**
     * Paga un mes de seguro (pago simulado). Si el paciente ya tiene un mes vigente, el nuevo empieza al
     * dia siguiente de que termine. Solo se puede adelantar un mes.
     */
    public static Afiliacion contratar(PacienteId pacienteId, List<Afiliacion> anteriores, String metodoPago,
                                       LocalDateTime ahora) {
        if (pacienteId == null) {
            throw new DomainException("El seguro necesita un paciente");
        }
        if (metodoPago == null || metodoPago.isBlank() || metodoPago.trim().length() > 40) {
            throw new DomainException("El metodo de pago es obligatorio (maximo 40 caracteres)");
        }
        LocalDate hoy = ahora.toLocalDate();
        if (anteriores.stream().anyMatch(a -> a.desde().isAfter(hoy))) {
            throw new DomainException("Ya tienes pagado el siguiente mes de seguro");
        }
        LocalDate desde = anteriores.stream()
                .filter(a -> a.cubre(hoy))
                .map(a -> a.hasta().plusDays(1))
                .max(LocalDate::compareTo)
                .orElse(hoy);
        return new Afiliacion(null, pacienteId, desde, desde.plusMonths(1).minusDays(1), PlanSeguro.PRECIO_MENSUAL,
                metodoPago.trim(), ahora);
    }

    public static Afiliacion reconstruir(AfiliacionId id, PacienteId pacienteId, LocalDate desde, LocalDate hasta,
                                         Dinero monto, String metodoPago, LocalDateTime fechaPago) {
        return new Afiliacion(id, pacienteId, desde, hasta, monto, metodoPago, fechaPago);
    }

    public boolean cubre(LocalDate fecha) {
        return !fecha.isBefore(desde) && !fecha.isAfter(hasta);
    }

    public AfiliacionId id() {
        return id;
    }

    public PacienteId pacienteId() {
        return pacienteId;
    }

    public LocalDate desde() {
        return desde;
    }

    public LocalDate hasta() {
        return hasta;
    }

    public Dinero monto() {
        return monto;
    }

    public String metodoPago() {
        return metodoPago;
    }

    public LocalDateTime fechaPago() {
        return fechaPago;
    }
}

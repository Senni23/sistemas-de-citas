package com.clinica.citas.domain.seguro;

import com.clinica.citas.domain.catalogo.Especialidad;
import com.clinica.citas.domain.catalogo.EspecialidadRepository;
import com.clinica.citas.domain.catalogo.Servicio;
import com.clinica.citas.domain.catalogo.ServicioId;
import com.clinica.citas.domain.catalogo.ServicioRepository;
import com.clinica.citas.domain.citas.Cita;
import com.clinica.citas.domain.citas.CitaId;
import com.clinica.citas.domain.citas.CitaRepository;
import com.clinica.citas.domain.pacientes.PacienteId;
import com.clinica.citas.domain.shared.DomainException;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

/**
 * Servicio de dominio: decide si una cita entra en el seguro. Cada beneficio se usa una sola vez por cada
 * mes pagado, contando por la fecha de la cita; las citas canceladas no gastan el beneficio.
 */
public class CoberturaSeguro {

    private final AfiliacionRepository afiliaciones;
    private final CitaRepository citas;
    private final ServicioRepository servicios;
    private final EspecialidadRepository especialidades;

    public CoberturaSeguro(AfiliacionRepository afiliaciones, CitaRepository citas, ServicioRepository servicios,
                           EspecialidadRepository especialidades) {
        this.afiliaciones = afiliaciones;
        this.citas = citas;
        this.servicios = servicios;
        this.especialidades = especialidades;
    }

    /** El beneficio que se puede aplicar a una cita de ese servicio y fecha, si queda disponible. */
    public Optional<Beneficio> disponible(PacienteId pacienteId, ServicioId servicioId, LocalDate fecha, CitaId excluir) {
        if (servicioId == null) {
            return Optional.empty();
        }
        Optional<Afiliacion> mes = mesQueCubre(pacienteId, fecha);
        if (mes.isEmpty()) {
            return Optional.empty();
        }
        return beneficioDelServicio(servicioId).filter(b -> !usado(mes.get(), b, excluir));
    }

    /** True si ya se uso ese beneficio dentro del mes de seguro indicado. */
    public boolean usado(Afiliacion mes, Beneficio beneficio, CitaId excluir) {
        return citas.listarPorPaciente(mes.pacienteId()).stream()
                .filter(Cita::estaActiva)
                .filter(c -> excluir == null || !Objects.equals(c.id(), excluir))
                .anyMatch(c -> c.beneficio() == beneficio && mes.cubre(c.horario().fecha()));
    }

    /** Una cita cubierta solo puede moverse (o reactivarse) a una fecha donde su beneficio siga libre. */
    public void exigirDisponible(Cita cita, LocalDate fecha) {
        if (cita.beneficio() == null) {
            return;
        }
        Afiliacion mes = mesQueCubre(cita.pacienteId(), fecha).orElseThrow(() -> new DomainException(
                "La cita esta cubierta por el seguro: la fecha debe estar dentro de un mes pagado"));
        if (usado(mes, cita.beneficio(), cita.id())) {
            throw new DomainException("El beneficio del seguro de ese mes ya fue usado en otra cita");
        }
    }

    public Optional<Afiliacion> mesQueCubre(PacienteId pacienteId, LocalDate fecha) {
        return afiliaciones.listarPorPaciente(pacienteId).stream().filter(a -> a.cubre(fecha)).findFirst();
    }

    private Optional<Beneficio> beneficioDelServicio(ServicioId servicioId) {
        Optional<Servicio> servicio = servicios.buscarPorId(servicioId);
        return servicio.flatMap(s -> especialidades.buscarPorId(s.especialidadId())
                .map(Especialidad::nombre)
                .flatMap(especialidad -> PlanSeguro.beneficioDe(s.nombre(), especialidad)));
    }
}

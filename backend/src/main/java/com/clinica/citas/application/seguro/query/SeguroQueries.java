package com.clinica.citas.application.seguro.query;

import com.clinica.citas.application.seguro.view.AfiliacionView;
import com.clinica.citas.application.seguro.view.AfiliadosView;
import com.clinica.citas.application.seguro.view.CoberturaView;
import com.clinica.citas.application.seguro.view.MiSeguroView;
import com.clinica.citas.application.shared.Query;

import java.time.LocalDate;

public final class SeguroQueries {

    private SeguroQueries() {
    }

    public record MiSeguro(Long pacienteId) implements Query<MiSeguroView> {
    }

    public record Afiliados() implements Query<AfiliadosView> {
    }

    public record AfiliacionPorId(Long id) implements Query<AfiliacionView> {
    }

    /** Si una cita de ese servicio y fecha saldria cubierta por el seguro del paciente. */
    public record Cobertura(Long pacienteId, Long servicioId, LocalDate fecha) implements Query<CoberturaView> {
    }
}

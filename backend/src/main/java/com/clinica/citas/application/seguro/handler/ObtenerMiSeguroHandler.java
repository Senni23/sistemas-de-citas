package com.clinica.citas.application.seguro.handler;

import com.clinica.citas.application.seguro.query.SeguroQueries;
import com.clinica.citas.application.seguro.view.AfiliacionView;
import com.clinica.citas.application.seguro.view.MiSeguroView;
import com.clinica.citas.application.shared.QueryHandler;
import com.clinica.citas.domain.pacientes.PacienteId;
import com.clinica.citas.domain.seguro.Afiliacion;
import com.clinica.citas.domain.seguro.AfiliacionRepository;
import com.clinica.citas.domain.seguro.Beneficio;
import com.clinica.citas.domain.seguro.CoberturaSeguro;
import com.clinica.citas.domain.seguro.PlanSeguro;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class ObtenerMiSeguroHandler implements QueryHandler<SeguroQueries.MiSeguro, MiSeguroView> {

    private final AfiliacionRepository afiliaciones;
    private final CoberturaSeguro cobertura;
    private final Clock reloj;

    public ObtenerMiSeguroHandler(AfiliacionRepository afiliaciones, CoberturaSeguro cobertura, Clock reloj) {
        this.afiliaciones = afiliaciones;
        this.cobertura = cobertura;
        this.reloj = reloj;
    }

    @Override
    @Transactional(readOnly = true)
    public MiSeguroView handle(SeguroQueries.MiSeguro q) {
        LocalDate hoy = LocalDate.now(reloj);
        List<Afiliacion> pagos = afiliaciones.listarPorPaciente(new PacienteId(q.pacienteId())).stream()
                .sorted(Comparator.comparing(Afiliacion::desde).reversed()).toList();
        Optional<Afiliacion> vigente = pagos.stream().filter(a -> a.cubre(hoy)).findFirst();
        return new MiSeguroView(PlanSeguro.NOMBRE, PlanSeguro.PRECIO_MENSUAL.valor(), vigente.isPresent(),
                vigente.map(Afiliacion::desde).orElse(null), vigente.map(Afiliacion::hasta).orElse(null),
                pagos.stream().anyMatch(a -> a.desde().isAfter(hoy)),
                vigente.map(a -> !cobertura.usado(a, Beneficio.CONSULTA_MEDICINA_GENERAL, null)).orElse(false),
                vigente.map(a -> !cobertura.usado(a, Beneficio.ANALISIS_DE_SANGRE, null)).orElse(false),
                pagos.stream().map(AfiliacionView::de).toList());
    }
}

package com.clinica.citas.application.seguro.handler;

import com.clinica.citas.application.seguro.query.SeguroQueries;
import com.clinica.citas.application.seguro.view.AfiliadosView;
import com.clinica.citas.application.shared.QueryHandler;
import com.clinica.citas.domain.pacientes.Paciente;
import com.clinica.citas.domain.pacientes.PacienteId;
import com.clinica.citas.domain.pacientes.PacienteRepository;
import com.clinica.citas.domain.seguro.Afiliacion;
import com.clinica.citas.domain.seguro.AfiliacionRepository;
import com.clinica.citas.domain.seguro.PlanSeguro;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Caso de uso: ver los pacientes con seguro vigente hoy. */
@Service
public class ListarAfiliadosHandler implements QueryHandler<SeguroQueries.Afiliados, AfiliadosView> {

    private final AfiliacionRepository afiliaciones;
    private final PacienteRepository pacientes;
    private final Clock reloj;

    public ListarAfiliadosHandler(AfiliacionRepository afiliaciones, PacienteRepository pacientes, Clock reloj) {
        this.afiliaciones = afiliaciones;
        this.pacientes = pacientes;
        this.reloj = reloj;
    }

    @Override
    @Transactional(readOnly = true)
    public AfiliadosView handle(SeguroQueries.Afiliados q) {
        LocalDate hoy = LocalDate.now(reloj);
        List<Afiliacion> vigentes = afiliaciones.listarVigentes(hoy);
        Map<PacienteId, Paciente> porId = pacientes
                .listarPorIds(vigentes.stream().map(Afiliacion::pacienteId).distinct().toList()).stream()
                .collect(Collectors.toMap(Paciente::id, Function.identity()));
        List<AfiliadosView.Afiliado> lista = vigentes.stream()
                .filter(a -> porId.containsKey(a.pacienteId()))
                .map(a -> {
                    Paciente p = porId.get(a.pacienteId());
                    return new AfiliadosView.Afiliado(a.pacienteId().valor(), p.nombre().completo(), p.dni().valor(),
                            a.desde(), a.hasta());
                })
                .sorted(Comparator.comparing(AfiliadosView.Afiliado::nombre))
                .toList();
        List<Afiliacion> todas = afiliaciones.listar();
        YearMonth mes = YearMonth.from(hoy);
        return new AfiliadosView(lista.size(), PlanSeguro.PRECIO_MENSUAL.valor(),
                sumar(todas.stream().filter(a -> YearMonth.from(a.fechaPago()).equals(mes)).toList()),
                sumar(todas), lista);
    }

    private static BigDecimal sumar(List<Afiliacion> lista) {
        return lista.stream().map(a -> a.monto().valor()).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}

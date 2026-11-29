package com.clinica.citas.application.seguro.handler;

import com.clinica.citas.application.seguro.query.SeguroQueries;
import com.clinica.citas.application.seguro.view.CoberturaView;
import com.clinica.citas.application.shared.QueryHandler;
import com.clinica.citas.domain.catalogo.ServicioId;
import com.clinica.citas.domain.pacientes.PacienteId;
import com.clinica.citas.domain.seguro.CoberturaSeguro;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ConsultarCoberturaHandler implements QueryHandler<SeguroQueries.Cobertura, CoberturaView> {

    private final CoberturaSeguro cobertura;

    public ConsultarCoberturaHandler(CoberturaSeguro cobertura) {
        this.cobertura = cobertura;
    }

    @Override
    @Transactional(readOnly = true)
    public CoberturaView handle(SeguroQueries.Cobertura q) {
        return cobertura.disponible(new PacienteId(q.pacienteId()), new ServicioId(q.servicioId()), q.fecha(), null)
                .map(b -> new CoberturaView(true, b.name()))
                .orElseGet(() -> new CoberturaView(false, null));
    }
}

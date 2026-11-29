package com.clinica.citas.application.seguro.handler;

import com.clinica.citas.application.seguro.query.SeguroQueries;
import com.clinica.citas.application.seguro.view.AfiliacionView;
import com.clinica.citas.application.shared.QueryHandler;
import com.clinica.citas.domain.seguro.AfiliacionId;
import com.clinica.citas.domain.seguro.AfiliacionRepository;
import com.clinica.citas.domain.shared.RecursoNoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ObtenerAfiliacionHandler implements QueryHandler<SeguroQueries.AfiliacionPorId, AfiliacionView> {

    private final AfiliacionRepository afiliaciones;

    public ObtenerAfiliacionHandler(AfiliacionRepository afiliaciones) {
        this.afiliaciones = afiliaciones;
    }

    @Override
    @Transactional(readOnly = true)
    public AfiliacionView handle(SeguroQueries.AfiliacionPorId q) {
        return AfiliacionView.de(RecursoNoEncontradoException.requerir(
                afiliaciones.buscarPorId(new AfiliacionId(q.id())), "Afiliacion no encontrada: " + q.id()));
    }
}

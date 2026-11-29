package com.clinica.citas.application.seguro.handler;

import com.clinica.citas.application.seguro.command.SeguroCommands;
import com.clinica.citas.application.seguro.view.AfiliacionView;
import com.clinica.citas.application.shared.CommandHandler;
import com.clinica.citas.domain.pacientes.PacienteId;
import com.clinica.citas.domain.pacientes.PacienteRepository;
import com.clinica.citas.domain.seguro.Afiliacion;
import com.clinica.citas.domain.seguro.AfiliacionRepository;
import com.clinica.citas.domain.shared.RecursoNoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;

/** Caso de uso: pagar un mes de seguro (pago simulado). */
@Service
public class ContratarSeguroHandler implements CommandHandler<SeguroCommands.Contratar, AfiliacionView> {

    private final AfiliacionRepository afiliaciones;
    private final PacienteRepository pacientes;
    private final Clock reloj;

    public ContratarSeguroHandler(AfiliacionRepository afiliaciones, PacienteRepository pacientes, Clock reloj) {
        this.afiliaciones = afiliaciones;
        this.pacientes = pacientes;
        this.reloj = reloj;
    }

    @Override
    @Transactional
    public AfiliacionView handle(SeguroCommands.Contratar c) {
        PacienteId pacienteId = new PacienteId(c.pacienteId());
        RecursoNoEncontradoException.requerir(pacientes.buscarPorId(pacienteId), "Paciente no encontrado: " + c.pacienteId());
        Afiliacion nueva = Afiliacion.contratar(pacienteId, afiliaciones.listarPorPaciente(pacienteId), c.metodoPago(),
                LocalDateTime.now(reloj));
        return AfiliacionView.de(afiliaciones.guardar(nueva));
    }
}

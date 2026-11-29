package com.clinica.citas.application.citas.handler;

import com.clinica.citas.application.citas.command.CitaCommands;
import com.clinica.citas.application.citas.view.CitaView;
import com.clinica.citas.application.citas.view.CitaViewFactory;
import com.clinica.citas.application.shared.CommandHandler;
import com.clinica.citas.domain.catalogo.Servicio;
import com.clinica.citas.domain.catalogo.ServicioRepository;
import com.clinica.citas.domain.citas.Cita;
import com.clinica.citas.domain.citas.CitaId;
import com.clinica.citas.domain.citas.CitaRepository;
import com.clinica.citas.domain.seguro.Beneficio;
import com.clinica.citas.domain.seguro.CoberturaSeguro;
import com.clinica.citas.domain.shared.Dinero;
import com.clinica.citas.domain.shared.RecursoNoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Optional;

/** Caso de uso: pagar una cita (pago simulado). La cita queda pagada y CONFIRMADA. */
@Service
public class PagarCitaHandler implements CommandHandler<CitaCommands.Pagar, CitaView> {

    private final CitaRepository citas;
    private final ServicioRepository servicios;
    private final Clock reloj;
    private final CitaViewFactory vistas;
    private final CoberturaSeguro cobertura;

    public PagarCitaHandler(CitaRepository citas, ServicioRepository servicios, Clock reloj, CitaViewFactory vistas,
                            CoberturaSeguro cobertura) {
        this.citas = citas;
        this.servicios = servicios;
        this.reloj = reloj;
        this.vistas = vistas;
        this.cobertura = cobertura;
    }

    @Override
    @Transactional
    public CitaView handle(CitaCommands.Pagar c) {
        Cita cita = RecursoNoEncontradoException.requerir(citas.buscarPorId(new CitaId(c.id())), "Cita no encontrada: " + c.id());
        Dinero precio = cita.servicioId() == null ? null
                : servicios.buscarPorId(cita.servicioId()).map(Servicio::precio).orElse(null);
        // Una cita sin pagar que ahora entra en el seguro (por ejemplo, se contrato despues) no se cobra.
        Optional<Beneficio> beneficio = cita.estaPagada() || !cita.estaActiva() ? Optional.empty()
                : cobertura.disponible(cita.pacienteId(), cita.servicioId(), cita.horario().fecha(), cita.id());
        if (beneficio.isPresent()) {
            cita.cubrirConSeguro(beneficio.get(), LocalDateTime.now(reloj));
        } else {
            cita.pagar(c.metodoPago(), LocalDateTime.now(reloj), precio);
        }
        return vistas.construir(citas.guardar(cita));
    }
}

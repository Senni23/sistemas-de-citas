package com.clinica.citas.interfaces.rest.controller;

import com.clinica.citas.application.seguro.command.SeguroCommands;
import com.clinica.citas.application.seguro.handler.ConsultarCoberturaHandler;
import com.clinica.citas.application.seguro.handler.ContratarSeguroHandler;
import com.clinica.citas.application.seguro.handler.ListarAfiliadosHandler;
import com.clinica.citas.application.seguro.handler.ObtenerAfiliacionHandler;
import com.clinica.citas.application.seguro.handler.ObtenerMiSeguroHandler;
import com.clinica.citas.application.seguro.query.SeguroQueries;
import com.clinica.citas.application.seguro.view.AfiliacionView;
import com.clinica.citas.application.seguro.view.AfiliadosView;
import com.clinica.citas.application.seguro.view.CoberturaView;
import com.clinica.citas.application.seguro.view.MiSeguroView;
import com.clinica.citas.domain.identidad.Rol;
import com.clinica.citas.infrastructure.security.UsuarioPrincipal;
import com.clinica.citas.interfaces.rest.request.PagoRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.Objects;

/** Seguro mensual: el paciente lo paga y lo consulta; el personal ve cuantos pacientes lo tienen. */
@RestController
@RequestMapping("/api/seguro")
public class SeguroController {

    private final ContratarSeguroHandler contratar;
    private final ObtenerMiSeguroHandler miSeguro;
    private final ListarAfiliadosHandler afiliados;
    private final ObtenerAfiliacionHandler obtener;
    private final ConsultarCoberturaHandler cobertura;

    public SeguroController(ContratarSeguroHandler contratar, ObtenerMiSeguroHandler miSeguro,
                            ListarAfiliadosHandler afiliados, ObtenerAfiliacionHandler obtener,
                            ConsultarCoberturaHandler cobertura) {
        this.contratar = contratar;
        this.miSeguro = miSeguro;
        this.afiliados = afiliados;
        this.obtener = obtener;
        this.cobertura = cobertura;
    }

    @GetMapping("/mio")
    public MiSeguroView mio(@AuthenticationPrincipal UsuarioPrincipal principal) {
        return miSeguro.handle(new SeguroQueries.MiSeguro(exigirPaciente(principal)));
    }

    @PostMapping("/afiliaciones")
    public ResponseEntity<AfiliacionView> pagarMes(@RequestBody(required = false) PagoRequest body,
                                                   @AuthenticationPrincipal UsuarioPrincipal principal) {
        String metodo = body != null && body.metodoPago() != null ? body.metodoPago() : "TARJETA_SIMULADA";
        AfiliacionView creada = contratar.handle(new SeguroCommands.Contratar(exigirPaciente(principal), metodo));
        return RespuestasCreadas.creado(creada, creada.id());
    }

    @GetMapping("/afiliaciones/{id}")
    public AfiliacionView obtener(@PathVariable Long id, @AuthenticationPrincipal UsuarioPrincipal principal) {
        AfiliacionView vista = obtener.handle(new SeguroQueries.AfiliacionPorId(id));
        if (!principal.getUsuario().rol().esPersonalClinica()
                && !Objects.equals(vista.pacienteId(), principal.getPacienteId())) {
            throw new AccessDeniedException("No es tu afiliacion");
        }
        return vista;
    }

    @GetMapping("/afiliados")
    public AfiliadosView afiliados() {
        return afiliados.handle(new SeguroQueries.Afiliados());
    }

    @GetMapping("/cobertura")
    public CoberturaView cobertura(@RequestParam Long servicioId,
                                   @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                                   @AuthenticationPrincipal UsuarioPrincipal principal) {
        return cobertura.handle(new SeguroQueries.Cobertura(exigirPaciente(principal), servicioId, fecha));
    }

    private Long exigirPaciente(UsuarioPrincipal principal) {
        if (principal.getUsuario().rol() != Rol.PACIENTE) {
            throw new AccessDeniedException("Solo un paciente puede usar su seguro");
        }
        return principal.getPacienteId();
    }
}

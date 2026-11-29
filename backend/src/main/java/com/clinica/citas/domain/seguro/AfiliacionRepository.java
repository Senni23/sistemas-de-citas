package com.clinica.citas.domain.seguro;

import com.clinica.citas.domain.pacientes.PacienteId;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Contrato de persistencia de las afiliaciones al seguro. */
public interface AfiliacionRepository {

    Afiliacion guardar(Afiliacion afiliacion);

    Optional<Afiliacion> buscarPorId(AfiliacionId id);

    List<Afiliacion> listarPorPaciente(PacienteId pacienteId);

    /** Las afiliaciones que cubren la fecha indicada. */
    List<Afiliacion> listarVigentes(LocalDate fecha);

    List<Afiliacion> listar();
}

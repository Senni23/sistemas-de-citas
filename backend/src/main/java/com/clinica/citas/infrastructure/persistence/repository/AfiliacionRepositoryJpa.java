package com.clinica.citas.infrastructure.persistence.repository;

import com.clinica.citas.domain.pacientes.PacienteId;
import com.clinica.citas.domain.seguro.Afiliacion;
import com.clinica.citas.domain.seguro.AfiliacionId;
import com.clinica.citas.domain.seguro.AfiliacionRepository;
import com.clinica.citas.domain.shared.Dinero;
import com.clinica.citas.infrastructure.persistence.entity.AfiliacionJpaEntity;
import com.clinica.citas.infrastructure.persistence.springdata.AfiliacionJpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public class AfiliacionRepositoryJpa implements AfiliacionRepository {

    private final AfiliacionJpaRepository jpa;

    public AfiliacionRepositoryJpa(AfiliacionJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Afiliacion guardar(Afiliacion a) {
        return aDominio(jpa.save(new AfiliacionJpaEntity(a.id() != null ? a.id().valor() : null, a.pacienteId().valor(),
                a.desde(), a.hasta(), a.monto().valor(), a.metodoPago(), a.fechaPago())));
    }

    @Override
    public Optional<Afiliacion> buscarPorId(AfiliacionId id) {
        return jpa.findById(id.valor()).map(this::aDominio);
    }

    @Override
    public List<Afiliacion> listarPorPaciente(PacienteId pacienteId) {
        return jpa.findByPacienteId(pacienteId.valor()).stream().map(this::aDominio).toList();
    }

    @Override
    public List<Afiliacion> listarVigentes(LocalDate fecha) {
        return jpa.findByDesdeLessThanEqualAndHastaGreaterThanEqual(fecha, fecha).stream().map(this::aDominio).toList();
    }

    @Override
    public List<Afiliacion> listar() {
        return jpa.findAll().stream().map(this::aDominio).toList();
    }

    private Afiliacion aDominio(AfiliacionJpaEntity e) {
        return Afiliacion.reconstruir(new AfiliacionId(e.getId()), new PacienteId(e.getPacienteId()), e.getDesde(),
                e.getHasta(), Dinero.reconstruir(e.getMonto()), e.getMetodoPago(), e.getFechaPago());
    }
}

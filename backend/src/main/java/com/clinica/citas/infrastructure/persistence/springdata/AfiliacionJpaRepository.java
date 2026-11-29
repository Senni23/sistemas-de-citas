package com.clinica.citas.infrastructure.persistence.springdata;

import com.clinica.citas.infrastructure.persistence.entity.AfiliacionJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface AfiliacionJpaRepository extends JpaRepository<AfiliacionJpaEntity, Long> {

    List<AfiliacionJpaEntity> findByPacienteId(Long pacienteId);

    List<AfiliacionJpaEntity> findByDesdeLessThanEqualAndHastaGreaterThanEqual(LocalDate desde, LocalDate hasta);
}

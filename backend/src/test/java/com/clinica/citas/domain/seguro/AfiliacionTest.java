package com.clinica.citas.domain.seguro;

import com.clinica.citas.domain.finanzas.TarifasDeDesarrollo;
import com.clinica.citas.domain.pacientes.PacienteId;
import com.clinica.citas.domain.shared.Dinero;
import com.clinica.citas.domain.shared.DomainException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AfiliacionTest {

    private static final PacienteId PACIENTE = new PacienteId(1L);
    private static final LocalDateTime AHORA = LocalDateTime.of(2026, 11, 28, 10, 0);

    private Afiliacion contratar(List<Afiliacion> anteriores, LocalDateTime cuando) {
        return Afiliacion.contratar(PACIENTE, anteriores, "TARJETA_SIMULADA", cuando);
    }

    @Test
    @DisplayName("El primer pago cuesta S/ 100 y cubre un mes desde hoy")
    void primerPago_cubreUnMes() {
        Afiliacion a = contratar(List.of(), AHORA);

        assertThat(a.monto()).isEqualTo(Dinero.de("100"));
        assertThat(a.desde()).isEqualTo(LocalDate.of(2026, 11, 28));
        assertThat(a.hasta()).isEqualTo(LocalDate.of(2026, 12, 27));
        assertThat(a.cubre(a.desde())).isTrue();
        assertThat(a.cubre(a.hasta())).isTrue();
        assertThat(a.cubre(a.hasta().plusDays(1))).isFalse();
    }

    @Test
    @DisplayName("Si ya esta vigente, el siguiente mes empieza cuando termina el actual")
    void renovacion_empiezaAlTerminarElMesActual() {
        Afiliacion actual = contratar(List.of(), AHORA);

        Afiliacion siguiente = contratar(List.of(actual), AHORA.plusDays(3));

        assertThat(siguiente.desde()).isEqualTo(actual.hasta().plusDays(1));
    }

    @Test
    @DisplayName("Solo se puede adelantar un mes")
    void noSeAdelantanDosMeses() {
        Afiliacion actual = contratar(List.of(), AHORA);
        Afiliacion siguiente = contratar(List.of(actual), AHORA);

        assertThatThrownBy(() -> contratar(List.of(actual, siguiente), AHORA))
                .isInstanceOf(DomainException.class).hasMessageContaining("siguiente mes");
    }

    @Test
    @DisplayName("Despues de vencer, un pago nuevo empieza el dia del pago")
    void pagoTrasVencer_empiezaHoy() {
        Afiliacion vieja = contratar(List.of(), AHORA.minusMonths(3));

        assertThat(contratar(List.of(vieja), AHORA).desde()).isEqualTo(AHORA.toLocalDate());
    }

    @Test
    @DisplayName("El plan cubre medicina general y el hemograma, nada mas")
    void beneficiosDelPlan() {
        assertThat(PlanSeguro.beneficioDe("Consulta de Medicina General", "Medicina General"))
                .contains(Beneficio.CONSULTA_MEDICINA_GENERAL);
        assertThat(PlanSeguro.beneficioDe("Hemograma", "Laboratorio")).contains(Beneficio.ANALISIS_DE_SANGRE);
        assertThat(PlanSeguro.beneficioDe("Urocultivo", "Laboratorio")).isEmpty();
        assertThat(PlanSeguro.beneficioDe("Consulta de Cardiologia", "Cardiologia")).isEmpty();
    }

    @Test
    @DisplayName("Comisiones del equipo de desarrollo: 5 % por cita pagada y 10 % por seguro")
    void comisiones() {
        assertThat(TarifasDeDesarrollo.comisionPorTransacciones(Dinero.de("130"))).isEqualTo(Dinero.de("6.50"));
        assertThat(TarifasDeDesarrollo.comisionPorSeguros(Dinero.de("300"))).isEqualTo(Dinero.de("30"));
    }
}

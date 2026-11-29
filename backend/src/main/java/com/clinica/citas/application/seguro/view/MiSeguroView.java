package com.clinica.citas.application.seguro.view;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** El estado del seguro del paciente: si esta vigente, hasta cuando y que le queda por usar este mes. */
public record MiSeguroView(String plan, BigDecimal precioMensual, boolean activo, LocalDate vigenteDesde,
                           LocalDate vigenteHasta, boolean siguienteMesPagado, boolean consultaDisponible,
                           boolean analisisDisponible, List<AfiliacionView> pagos) {
}

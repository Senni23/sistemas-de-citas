package com.clinica.citas.application.seguro.view;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Resumen para la administracion: cuantos pacientes tienen el seguro vigente y cuanto se ha cobrado. */
public record AfiliadosView(int totalAfiliados, BigDecimal precioMensual, BigDecimal cobradoEsteMes,
                            BigDecimal cobradoTotal, List<Afiliado> afiliados) {

    public record Afiliado(Long pacienteId, String nombre, String dni, LocalDate desde, LocalDate hasta) {
    }
}

package com.clinica.citas.application.seguro.view;

import com.clinica.citas.domain.seguro.Afiliacion;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Un mes de seguro pagado. */
public record AfiliacionView(Long id, Long pacienteId, LocalDate desde, LocalDate hasta, BigDecimal monto,
                             String metodoPago, LocalDateTime fechaPago) {

    public static AfiliacionView de(Afiliacion a) {
        return new AfiliacionView(a.id() != null ? a.id().valor() : null, a.pacienteId().valor(), a.desde(), a.hasta(),
                a.monto().valor(), a.metodoPago(), a.fechaPago());
    }
}

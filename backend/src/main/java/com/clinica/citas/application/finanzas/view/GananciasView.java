package com.clinica.citas.application.finanzas.view;

import java.math.BigDecimal;

/** Lo que corresponde al equipo de desarrollo: pagos fijos en dolares y comisiones en soles. */
public record GananciasView(BigDecimal ventaUsd, BigDecimal mantenimientoMensualUsd, int porcentajeTransaccion,
                            int porcentajeSeguro, Periodo esteMes, Periodo total) {

    public record Periodo(long transacciones, BigDecimal cobradoCitas, BigDecimal comisionCitas, long pagosSeguro,
                          BigDecimal cobradoSeguros, BigDecimal comisionSeguros, BigDecimal totalComisiones) {
    }
}

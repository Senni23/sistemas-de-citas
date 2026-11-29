package com.clinica.citas.domain.finanzas;

import com.clinica.citas.domain.shared.Dinero;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Lo que la clinica paga al equipo que desarrollo el sistema: la venta de la pagina (US$ 2000, una sola vez),
 * el mantenimiento en linea con actualizaciones (US$ 100 al mes), el 5 % de cada pago de cita y el 10 % de
 * cada pago de seguro. Las comisiones salen de lo cobrado: el paciente no paga mas por ellas.
 */
public final class TarifasDeDesarrollo {

    public static final BigDecimal VENTA_USD = new BigDecimal("2000");
    public static final BigDecimal MANTENIMIENTO_MENSUAL_USD = new BigDecimal("100");
    public static final int PORCENTAJE_POR_TRANSACCION = 5;
    public static final int PORCENTAJE_POR_SEGURO = 10;

    private TarifasDeDesarrollo() {
    }

    public static Dinero comisionPorTransacciones(Dinero cobrado) {
        return porcentaje(cobrado, PORCENTAJE_POR_TRANSACCION);
    }

    public static Dinero comisionPorSeguros(Dinero cobrado) {
        return porcentaje(cobrado, PORCENTAJE_POR_SEGURO);
    }

    private static Dinero porcentaje(Dinero base, int porcentaje) {
        return new Dinero(base.valor().multiply(BigDecimal.valueOf(porcentaje))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP));
    }
}

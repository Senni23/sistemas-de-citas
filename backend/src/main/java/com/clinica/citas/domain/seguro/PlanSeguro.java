package com.clinica.citas.domain.seguro;

import com.clinica.citas.domain.shared.Dinero;

import java.util.Optional;

/**
 * El unico plan de seguro de la clinica: S/ 100 al mes. Cada mes pagado incluye una consulta de medicina
 * general y un analisis de sangre (hemograma). Si cambia el precio o lo que cubre, se cambia aqui.
 */
public final class PlanSeguro {

    public static final String NOMBRE = "Seguro Mensual MEDICENTER";
    public static final Dinero PRECIO_MENSUAL = Dinero.de("100");
    public static final String ESPECIALIDAD_CONSULTA = "Medicina General";
    public static final String ESPECIALIDAD_ANALISIS = "Laboratorio";
    public static final String SERVICIO_ANALISIS = "Hemograma";

    private PlanSeguro() {
    }

    /** Que beneficio del plan corresponde a un servicio, si es que el plan lo cubre. */
    public static Optional<Beneficio> beneficioDe(String servicio, String especialidad) {
        if (ESPECIALIDAD_CONSULTA.equalsIgnoreCase(especialidad)) {
            return Optional.of(Beneficio.CONSULTA_MEDICINA_GENERAL);
        }
        if (ESPECIALIDAD_ANALISIS.equalsIgnoreCase(especialidad) && SERVICIO_ANALISIS.equalsIgnoreCase(servicio)) {
            return Optional.of(Beneficio.ANALISIS_DE_SANGRE);
        }
        return Optional.empty();
    }
}

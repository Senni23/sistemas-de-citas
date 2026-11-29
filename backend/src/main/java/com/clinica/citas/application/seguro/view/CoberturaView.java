package com.clinica.citas.application.seguro.view;

/** Respuesta a "esta cita la cubre el seguro?". beneficio es null cuando no la cubre. */
public record CoberturaView(boolean cubierta, String beneficio) {
}

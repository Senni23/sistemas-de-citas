package com.clinica.citas.application.seguro.command;

import com.clinica.citas.application.seguro.view.AfiliacionView;
import com.clinica.citas.application.shared.Command;

public final class SeguroCommands {

    private SeguroCommands() {
    }

    /** Pagar (de forma simulada) un mes de seguro. */
    public record Contratar(Long pacienteId, String metodoPago) implements Command<AfiliacionView> {
    }
}

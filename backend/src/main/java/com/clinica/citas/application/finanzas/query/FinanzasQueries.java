package com.clinica.citas.application.finanzas.query;

import com.clinica.citas.application.finanzas.view.GananciasView;
import com.clinica.citas.application.shared.Query;

public final class FinanzasQueries {

    private FinanzasQueries() {
    }

    public record Ganancias() implements Query<GananciasView> {
    }
}

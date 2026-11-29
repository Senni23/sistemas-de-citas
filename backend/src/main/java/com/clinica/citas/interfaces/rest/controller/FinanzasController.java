package com.clinica.citas.interfaces.rest.controller;

import com.clinica.citas.application.finanzas.handler.ObtenerGananciasHandler;
import com.clinica.citas.application.finanzas.query.FinanzasQueries;
import com.clinica.citas.application.finanzas.view.GananciasView;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Pagos al equipo de desarrollo (solo administrador, ver SecurityConfig). */
@RestController
@RequestMapping("/api/finanzas")
public class FinanzasController {

    private final ObtenerGananciasHandler ganancias;

    public FinanzasController(ObtenerGananciasHandler ganancias) {
        this.ganancias = ganancias;
    }

    @GetMapping("/desarrolladores")
    public GananciasView desarrolladores() {
        return ganancias.handle(new FinanzasQueries.Ganancias());
    }
}

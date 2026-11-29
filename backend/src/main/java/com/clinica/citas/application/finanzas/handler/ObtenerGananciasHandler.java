package com.clinica.citas.application.finanzas.handler;

import com.clinica.citas.application.finanzas.query.FinanzasQueries;
import com.clinica.citas.application.finanzas.view.GananciasView;
import com.clinica.citas.application.shared.QueryHandler;
import com.clinica.citas.domain.citas.Cita;
import com.clinica.citas.domain.citas.CitaRepository;
import com.clinica.citas.domain.finanzas.TarifasDeDesarrollo;
import com.clinica.citas.domain.seguro.Afiliacion;
import com.clinica.citas.domain.seguro.AfiliacionRepository;
import com.clinica.citas.domain.shared.Dinero;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.YearMonth;
import java.util.List;

/**
 * Caso de uso: calcular las comisiones del equipo de desarrollo. Cuenta como transaccion cada cita pagada
 * con un monto mayor que cero y no cancelada; los pagos de seguro se cuentan aparte (10 %).
 */
@Service
public class ObtenerGananciasHandler implements QueryHandler<FinanzasQueries.Ganancias, GananciasView> {

    private final CitaRepository citas;
    private final AfiliacionRepository afiliaciones;
    private final Clock reloj;

    public ObtenerGananciasHandler(CitaRepository citas, AfiliacionRepository afiliaciones, Clock reloj) {
        this.citas = citas;
        this.afiliaciones = afiliaciones;
        this.reloj = reloj;
    }

    @Override
    @Transactional(readOnly = true)
    public GananciasView handle(FinanzasQueries.Ganancias q) {
        List<Cita> cobradas = citas.listar().stream()
                .filter(c -> c.estaPagada() && c.estaActiva() && c.monto() != null && c.monto().valor().signum() > 0)
                .toList();
        List<Afiliacion> seguros = afiliaciones.listar();
        YearMonth mes = YearMonth.now(reloj);
        return new GananciasView(TarifasDeDesarrollo.VENTA_USD, TarifasDeDesarrollo.MANTENIMIENTO_MENSUAL_USD,
                TarifasDeDesarrollo.PORCENTAJE_POR_TRANSACCION, TarifasDeDesarrollo.PORCENTAJE_POR_SEGURO,
                periodo(cobradas.stream().filter(c -> YearMonth.from(c.pago().fecha()).equals(mes)).toList(),
                        seguros.stream().filter(a -> YearMonth.from(a.fechaPago()).equals(mes)).toList()),
                periodo(cobradas, seguros));
    }

    private static GananciasView.Periodo periodo(List<Cita> citas, List<Afiliacion> seguros) {
        Dinero porCitas = new Dinero(citas.stream().map(c -> c.monto().valor()).reduce(BigDecimal.ZERO, BigDecimal::add));
        Dinero porSeguros = new Dinero(seguros.stream().map(a -> a.monto().valor()).reduce(BigDecimal.ZERO, BigDecimal::add));
        Dinero comisionCitas = TarifasDeDesarrollo.comisionPorTransacciones(porCitas);
        Dinero comisionSeguros = TarifasDeDesarrollo.comisionPorSeguros(porSeguros);
        return new GananciasView.Periodo(citas.size(),
                porCitas.valor(), comisionCitas.valor(), seguros.size(), porSeguros.valor(), comisionSeguros.valor(),
                comisionCitas.valor().add(comisionSeguros.valor()));
    }
}

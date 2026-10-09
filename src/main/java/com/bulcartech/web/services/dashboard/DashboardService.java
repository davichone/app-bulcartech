package com.bulcartech.web.services.dashboard;

import com.bulcartech.web.dto.dashboard.DashboardLectura;
import com.bulcartech.web.dto.dashboard.DashboardMensual;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import java.time.YearMonth;
import java.time.ZoneId;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

@Service
public class DashboardService {
    public static final ZoneId ZONA = ZoneId.of("America/Lima");
    private static final Logger log = LoggerFactory.getLogger(DashboardService.class);
    private final DashboardCalculoService calculo;
    private final DashboardResumenRepository resumen;
    private final boolean habilitado;
    private final AtomicBoolean falloReportado = new AtomicBoolean();

    public DashboardService(DashboardCalculoService calculo, DashboardResumenRepository resumen,
                            @Value("${dashboard.resumen.enabled:true}") boolean habilitado) {
        this.calculo = calculo;
        this.resumen = resumen;
        this.habilitado = habilitado;
    }

    // Sin transacción exterior: un fallo SQL del resumen no debe abortar el cálculo de respaldo.
    public DashboardLectura consultar(YearMonth periodo) {
        if (habilitado) {
            try {
                Optional<DashboardLectura> lectura = resumen.buscar(periodo);
                if (lectura.isPresent()) {
                    falloReportado.set(false);
                    return lectura.get();
                }
                resumen.solicitarFaltantes(periodo);
            } catch (DataAccessException ex) {
                if (falloReportado.compareAndSet(false, true)) {
                    log.warn("Dashboard: no se pudo leer el resumen; se usa cálculo directo. Revisar migración/conexión.", ex);
                }
            }
        }
        return DashboardLectura.directo(calculo.mensual(periodo));
    }

    public DashboardMensual mensual(YearMonth periodo) {
        return consultar(periodo).resumen();
    }
}

package com.bulcartech.web.services.dashboard;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import java.time.LocalDate;
import java.time.YearMonth;

@Configuration(proxyBeanMethods = false)
@EnableScheduling
@ConditionalOnProperty(name = "dashboard.resumen.enabled", havingValue = "true", matchIfMissing = true)
public class DashboardResumenJob {
    private static final Logger log = LoggerFactory.getLogger(DashboardResumenJob.class);
    private final DashboardResumenRepository resumen;
    private final DashboardActualizacionService actualizacion;
    private final int lote;
    private boolean migracionReportada;

    public DashboardResumenJob(DashboardResumenRepository resumen, DashboardActualizacionService actualizacion,
                               @Value("${dashboard.resumen.batch-size:12}") int lote) {
        this.resumen = resumen;
        this.actualizacion = actualizacion;
        this.lote = Math.max(1, Math.min(lote, 120));
    }

    // Primer intento al arrancar; fixedDelay espera a que termine el lote antes de contar el intervalo.
    @Scheduled(initialDelayString = "${dashboard.resumen.initial-delay-ms:5000}",
               fixedDelayString = "${dashboard.resumen.refresh-delay-ms:60000}")
    public void actualizar() {
        try {
            if (!resumen.instalado()) {
                if (!migracionReportada) {
                    log.warn("Dashboard: falta migracion_dashboard_resumen.sql; se mantiene el cálculo directo.");
                    migracionReportada = true;
                }
                return;
            }
            migracionReportada = false;
            YearMonth hoy = YearMonth.now(DashboardService.ZONA);
            resumen.solicitarFaltantes(hoy);
            // Finanzas se revisa siempre, incluso si no hay avisos, por el cambio de día.
            try {
                actualizacion.financiero();
            } catch (RuntimeException ex) {
                log.error("Dashboard: falló la actualización financiera; se reintentará.", ex);
            }
            int actualizados = 0;
            for (LocalDate periodo : resumen.pendientes(hoy, lote)) {
                try {
                    if (actualizacion.mensual(periodo)) actualizados++;
                } catch (RuntimeException ex) {
                    log.error("Dashboard: falló el periodo {}; sus avisos siguen pendientes.", periodo, ex);
                }
            }
            if (actualizados > 0) log.info("Dashboard: {} resúmenes mensuales actualizados.", actualizados);
        } catch (RuntimeException ex) {
            log.error("Dashboard: no se pudo procesar la cola; se reintentará.", ex);
        }
    }
}

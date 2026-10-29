package com.bulcartech.web.services.dashboard;

import com.bulcartech.web.dto.dashboard.DashboardLectura;
import com.bulcartech.web.dto.dashboard.DashboardMensual;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

@Repository
public class DashboardResumenRepository {
    private final JdbcTemplate jdbc;

    public DashboardResumenRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // Los dos meses, finanzas y sus avisos se leen en una sola fotografía SQL.
    public Optional<DashboardLectura> buscar(YearMonth periodo) {
        List<DashboardLectura> filas = jdbc.query("""
                select m.*,
                       a.ventas_brutas-a.devoluciones_ventas as ventas_anteriores,
                       a.compras_brutas-a.devoluciones_compras as compras_anteriores,
                       f.saldo_disponible, f.cuentas_cobrar, f.cuentas_cobrar_vencidas,
                       f.cuentas_pagar, f.cuentas_pagar_vencidas,
                       m.actualizado_en at time zone 'America/Lima' as actualizado_mensual,
                       a.actualizado_en at time zone 'America/Lima' as actualizado_anterior,
                       f.actualizado_en at time zone 'America/Lima' as actualizado_financiero,
                       (exists (select 1 from reportes.dashboard_pendientes p
                                where p.periodo in (m.periodo, a.periodo) or p.periodo is null)
                        or f.fecha_calculo <> (current_timestamp at time zone 'America/Lima')::date) as pendiente
                from reportes.dashboard_mensual m
                join reportes.dashboard_mensual a on a.periodo=(m.periodo-interval '1 month')::date
                cross join reportes.dashboard_financiero f
                where m.periodo=? and f.id=1
                """, (rs, row) -> {
            BigDecimal ventasBrutas = rs.getBigDecimal("ventas_brutas");
            BigDecimal devoluciones = rs.getBigDecimal("devoluciones_ventas");
            BigDecimal ventas = ventasBrutas.subtract(devoluciones);
            BigDecimal compras = rs.getBigDecimal("compras_brutas").subtract(rs.getBigDecimal("devoluciones_compras"));
            BigDecimal ingresos = rs.getBigDecimal("ingresos");
            BigDecimal egresos = rs.getBigDecimal("egresos");
            DashboardMensual resumen = new DashboardMensual(periodo, ventasBrutas, devoluciones, ventas,
                    DashboardCalculoService.variacion(ventas, rs.getBigDecimal("ventas_anteriores")),
                    compras, DashboardCalculoService.variacion(compras, rs.getBigDecimal("compras_anteriores")),
                    ingresos, egresos, ingresos.subtract(egresos), rs.getBigDecimal("saldo_disponible"),
                    rs.getBigDecimal("cuentas_cobrar"), rs.getBigDecimal("cuentas_cobrar_vencidas"),
                    rs.getBigDecimal("cuentas_pagar"), rs.getBigDecimal("cuentas_pagar_vencidas"),
                    rs.getBigDecimal("produccion_buena"), rs.getBigDecimal("produccion_rechazada"),
                    rs.getBigDecimal("extraccion_m3"), rs.getLong("ventas_confirmadas"),
                    rs.getLong("ventas_pendientes"), rs.getLong("compras_recibidas"), rs.getLong("compras_pendientes"));
            return new DashboardLectura(resumen, true, rs.getBoolean("pendiente"),
                    rs.getObject("actualizado_mensual", LocalDateTime.class),
                    rs.getObject("actualizado_anterior", LocalDateTime.class),
                    rs.getObject("actualizado_financiero", LocalDateTime.class));
        }, periodo.atDay(1));
        return filas.stream().findFirst();
    }

    // Sólo avisa si falta el resumen; no recalcula el historial desde una petición HTTP.
    public void solicitarFaltantes(YearMonth periodo) {
        jdbc.update("""
                insert into reportes.dashboard_pendientes(periodo)
                select candidato.periodo from (values (cast(? as date)), (cast(? as date))) candidato(periodo)
                where not exists (select 1 from reportes.dashboard_mensual m where m.periodo=candidato.periodo)
                  and not exists (select 1 from reportes.dashboard_pendientes p where p.periodo=candidato.periodo)
                """, periodo.atDay(1), periodo.minusMonths(1).atDay(1));
    }

    public List<LocalDate> pendientes(YearMonth actual, int limite) {
        return jdbc.query("""
                        select periodo from reportes.dashboard_pendientes where periodo is not null
                        group by periodo
                        order by case when periodo=? then 0 when periodo=? then 1 else 2 end, min(id)
                        limit ?
                        """, (rs, row) -> rs.getObject(1, LocalDate.class),
                actual.atDay(1), actual.minusMonths(1).atDay(1), limite);
    }

    public boolean instalado() {
        return Boolean.TRUE.equals(jdbc.queryForObject("""
                select to_regclass('reportes.dashboard_mensual') is not null
                   and to_regclass('reportes.dashboard_financiero') is not null
                   and to_regclass('reportes.dashboard_pendientes') is not null
                   and to_regprocedure('reportes.actualizar_dashboard_mes(date)') is not null
                   and to_regprocedure('reportes.actualizar_dashboard_financiero()') is not null
                """, Boolean.class));
    }
}

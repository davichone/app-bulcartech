package com.bulcartech.web.services.dashboard;

import com.bulcartech.web.dto.dashboard.DashboardMensual;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;

@Service
public class DashboardCalculoService {
    private final JdbcTemplate jdbc;

    public DashboardCalculoService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public DashboardMensual mensual(YearMonth periodo) {
        LocalDate desde = periodo.atDay(1);
        LocalDate hasta = periodo.plusMonths(1).atDay(1);
        LocalDate desdeAnterior = periodo.minusMonths(1).atDay(1);

        BigDecimal ventasBrutas = monto("select coalesce(sum(total),0) from comercial.ventas where estado='confirmada' and fecha>=? and fecha<?", desde, hasta);
        BigDecimal devoluciones = monto("select coalesce(sum(d.monto_total),0) from comercial.devoluciones_venta d join comercial.ventas v on v.id=d.venta_id where d.estado='registrada' and v.estado='confirmada' and d.fecha>=? and d.fecha<?", desde, hasta);
        BigDecimal ventasNetas = ventasBrutas.subtract(devoluciones);
        BigDecimal ventasAnteriores = monto("select coalesce(sum(total),0) from comercial.ventas where estado='confirmada' and fecha>=? and fecha<?", desdeAnterior, desde);
        BigDecimal devolucionesAnteriores = monto("select coalesce(sum(d.monto_total),0) from comercial.devoluciones_venta d join comercial.ventas v on v.id=d.venta_id where d.estado='registrada' and v.estado='confirmada' and d.fecha>=? and d.fecha<?", desdeAnterior, desde);
        ventasAnteriores = ventasAnteriores.subtract(devolucionesAnteriores);

        BigDecimal compras = monto("select coalesce(sum(total),0) from comercial.compras where estado='recibida' and fecha>=? and fecha<?", desde, hasta)
                .subtract(monto("select coalesce(sum(d.monto_total),0) from comercial.devoluciones_compra d join comercial.compras c on c.id=d.compra_id where d.estado='registrada' and c.estado='recibida' and d.fecha>=? and d.fecha<?", desde, hasta));
        BigDecimal comprasAnteriores = monto("select coalesce(sum(total),0) from comercial.compras where estado='recibida' and fecha>=? and fecha<?", desdeAnterior, desde)
                .subtract(monto("select coalesce(sum(d.monto_total),0) from comercial.devoluciones_compra d join comercial.compras c on c.id=d.compra_id where d.estado='registrada' and c.estado='recibida' and d.fecha>=? and d.fecha<?", desdeAnterior, desde));
        // Una transferencia interna mueve dinero entre cuentas, pero no constituye ingreso ni egreso del negocio.
        BigDecimal ingresos = monto("select coalesce(sum(monto),0) from finanzas.movimientos_caja_bancos where tipo_movimiento='ingreso' and origen_tabla is distinct from 'finanzas.transferencias' and fecha>=? and fecha<?", desde, hasta);
        BigDecimal egresos = monto("select coalesce(sum(monto),0) from finanzas.movimientos_caja_bancos where tipo_movimiento='egreso' and origen_tabla is distinct from 'finanzas.transferencias' and fecha>=? and fecha<?", desde, hasta);

        BigDecimal cuentasCobrar = monto("select coalesce(sum(greatest(monto_total-monto_pagado,0)),0) from finanzas.cuentas_por_cobrar where estado in ('pendiente','parcial','vencido')");
        BigDecimal cuentasCobrarVencidas = monto("select coalesce(sum(greatest(monto_total-monto_pagado,0)),0) from finanzas.cuentas_por_cobrar where estado in ('pendiente','parcial','vencido') and fecha_vencimiento < (current_timestamp at time zone 'America/Lima')::date");
        BigDecimal cuentasPagar = monto("select coalesce(sum(greatest(monto_total-monto_pagado,0)),0) from finanzas.cuentas_por_pagar where estado in ('pendiente','parcial','vencido')");
        BigDecimal cuentasPagarVencidas = monto("select coalesce(sum(greatest(monto_total-monto_pagado,0)),0) from finanzas.cuentas_por_pagar where estado in ('pendiente','parcial','vencido') and fecha_vencimiento < (current_timestamp at time zone 'America/Lima')::date");

        return new DashboardMensual(periodo, ventasBrutas, devoluciones, ventasNetas,
                variacion(ventasNetas, ventasAnteriores), compras, variacion(compras, comprasAnteriores),
                ingresos, egresos, ingresos.subtract(egresos),
                monto("select coalesce(sum(saldo_actual),0) from finanzas.cuentas_financieras where activo=true and moneda='PEN'"),
                cuentasCobrar, cuentasCobrarVencidas, cuentasPagar, cuentasPagarVencidas,
                monto("select coalesce(sum(d.cantidad_buena),0) from produccion.produccion_detalle d join produccion.registros_produccion r on r.id=d.registro_id where r.fecha>=? and r.fecha<?", desde, hasta),
                monto("select coalesce(sum(d.cantidad_rechazada),0) from produccion.produccion_detalle d join produccion.registros_produccion r on r.id=d.registro_id where r.fecha>=? and r.fecha<?", desde, hasta),
                monto("select coalesce(sum(d.cantidad_extraida),0) "
                        + "from extraccion.extraccion_detalle d "
                        + "join extraccion.registros_extraccion r on r.id=d.registro_id "
                        + "join inventario.productos p on p.id=d.producto_id "
                        + "join general.unidades_medida u on u.id=p.unidad_medida_id "
                        + "where upper(u.codigo)='M3' and r.fecha>=? and r.fecha<?", desde, hasta),
                cantidad("select count(*) from comercial.ventas where estado='confirmada' and fecha>=? and fecha<?", desde, hasta),
                cantidad("select count(*) from comercial.ventas where estado='pendiente' and fecha>=? and fecha<?", desde, hasta),
                cantidad("select count(*) from comercial.compras where estado='recibida' and fecha>=? and fecha<?", desde, hasta),
                cantidad("select count(*) from comercial.compras where estado='pendiente' and fecha>=? and fecha<?", desde, hasta));
    }

    private BigDecimal monto(String sql, Object... args) {
        BigDecimal value = jdbc.queryForObject(sql, BigDecimal.class, args);
        return value == null ? BigDecimal.ZERO : value;
    }

    private long cantidad(String sql, Object... args) {
        Long value = jdbc.queryForObject(sql, Long.class, args);
        return value == null ? 0 : value;
    }

    static BigDecimal variacion(BigDecimal actual, BigDecimal anterior) {
        if (anterior.signum() == 0) return actual.signum() == 0 ? BigDecimal.ZERO : new BigDecimal("100");
        return actual.subtract(anterior).multiply(new BigDecimal("100"))
                .divide(anterior.abs(), 1, RoundingMode.HALF_UP);
    }
}

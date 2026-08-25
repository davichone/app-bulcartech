package com.bulcartech.web.dto.dashboard;

import java.math.BigDecimal;
import java.time.YearMonth;

public record DashboardMensual(
        YearMonth periodo,
        BigDecimal ventasBrutas,
        BigDecimal devoluciones,
        BigDecimal ventasNetas,
        BigDecimal variacionVentas,
        BigDecimal compras,
        BigDecimal variacionCompras,
        BigDecimal ingresos,
        BigDecimal egresos,
        BigDecimal flujoNeto,
        BigDecimal saldoDisponible,
        BigDecimal cuentasCobrar,
        BigDecimal cuentasCobrarVencidas,
        BigDecimal cuentasPagar,
        BigDecimal cuentasPagarVencidas,
        BigDecimal produccionBuena,
        BigDecimal produccionRechazada,
        BigDecimal extraccion,
        long ventasConfirmadas,
        long ventasPendientes,
        long comprasRecibidas,
        long comprasPendientes) {
}

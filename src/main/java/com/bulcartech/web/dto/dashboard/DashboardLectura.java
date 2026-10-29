package com.bulcartech.web.dto.dashboard;

import java.time.LocalDateTime;

public record DashboardLectura(
        DashboardMensual resumen,
        boolean precalculado,
        boolean pendiente,
        LocalDateTime actualizadoMensual,
        LocalDateTime actualizadoAnterior,
        LocalDateTime actualizadoFinanciero) {
    public static DashboardLectura directo(DashboardMensual resumen) {
        return new DashboardLectura(resumen,
                false,
                false,
                null,
                null,
                null);
    }
}

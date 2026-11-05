package com.bulcartech.web.api.android.extraccion.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record AndroidExtraccionResponse(
        Long id, LocalDate fecha, Long canteraId, String cantera, Long almacenDestinoId,
        String almacenDestino, Long operadorId, String operador, Long maquinaId, String maquina,
        String observaciones, List<Detalle> detalles
) {
    public record Detalle(Long id, Long productoId, String producto, BigDecimal cantidad) { }
}

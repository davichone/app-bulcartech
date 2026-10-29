package com.bulcartech.web.dto.inventario;

import java.math.BigDecimal;

public record StockMovementCommand(
        Long almacenId,
        Long productoId,
        String tipoMovimientoCodigo,
        BigDecimal cantidad,
        String documentoReferencia,
        String origenTabla,
        Long origenId,
        String observaciones
) {
}

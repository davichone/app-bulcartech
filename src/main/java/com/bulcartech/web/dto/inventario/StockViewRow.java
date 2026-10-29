package com.bulcartech.web.dto.inventario;

import com.bulcartech.web.entities.inventario.Producto;

import java.math.BigDecimal;
import java.util.Map;

public record StockViewRow(Producto producto, Map<Long, BigDecimal> cantidades, BigDecimal total) {
    public BigDecimal cantidadEn(Long almacenId) {
        return cantidades.getOrDefault(almacenId, BigDecimal.ZERO);
    }
}

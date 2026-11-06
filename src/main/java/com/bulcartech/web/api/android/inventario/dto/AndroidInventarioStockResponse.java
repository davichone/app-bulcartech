package com.bulcartech.web.api.android.inventario.dto;

import java.math.BigDecimal;
import java.util.List;

public record AndroidInventarioStockResponse(
        List<Almacen> almacenes,
        List<ProductoStock> productos
) {
    public record Almacen(Long id, String codigo, String nombre) { }
    public record ProductoStock(Long id, String codigo, String nombre, String unidadMedida,
                                BigDecimal total, List<CantidadAlmacen> cantidades) { }
    public record CantidadAlmacen(Long almacenId, BigDecimal cantidad) { }
}

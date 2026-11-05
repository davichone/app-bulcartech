package com.bulcartech.web.api.android.produccion.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record AndroidProduccionResponse(
        Long id, LocalDate fecha, Long almacenId, BigDecimal horas, Long responsableId, String observaciones,
        List<Detalle> detalles
) {
    public record Detalle(Long id, Long productoId, String producto, Integer cantidadBuena,
                          Integer cantidadRechazada, String motivoRechazo, List<Consumo> consumos) { }
    public record Consumo(Long productoId, String producto, BigDecimal cantidad) { }
}

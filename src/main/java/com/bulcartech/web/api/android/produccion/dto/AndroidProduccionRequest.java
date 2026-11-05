package com.bulcartech.web.api.android.produccion.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record AndroidProduccionRequest(
        @NotNull Long almacenId,
        Long responsableId,
        @NotNull LocalDate fecha,
        @NotNull @DecimalMin("0.01") BigDecimal horas,
        @NotNull Long productoId,
        @NotNull @Min(0) Integer cantidadBuena,
        @NotNull @Min(0) Integer cantidadRechazada,
        @Size(max = 200) String motivoRechazo,
        @Size(max = 1000) String observaciones,
        @NotNull @Size(min = 1) List<@Valid Consumo> consumos
) {
    public record Consumo(@NotNull Long productoId, @NotNull @DecimalMin("0.0001") BigDecimal cantidad) { }
}

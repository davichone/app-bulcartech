package com.bulcartech.web.api.android.extraccion.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record AndroidExtraccionRequest(
        @NotNull Long canteraId,
        @NotNull Long almacenDestinoId,
        Long operadorId,
        Long maquinaId,
        @NotNull LocalDate fecha,
        @Size(max = 1000) String observaciones,
        @NotNull @Size(min = 1) List<@Valid Detalle> detalles
) {
    public record Detalle(@NotNull Long productoId,
                          @NotNull @DecimalMin("0.001") BigDecimal cantidad) { }
}

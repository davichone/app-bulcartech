package com.bulcartech.web.api.android.inventario.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AndroidInventarioProductoRequest(
        @NotBlank @Size(max = 30) String codigo,
        @NotBlank @Size(max = 150) String nombre,
        @NotNull Long categoriaId,
        @NotNull Long unidadMedidaId,
        @NotNull Boolean activo
) { }

package com.bulcartech.web.api.android.inventario.dto;

public record AndroidInventarioProductoResponse(
        Long id,
        String codigo,
        String nombre,
        Long categoriaId,
        String categoria,
        Long unidadMedidaId,
        String unidadMedida,
        Boolean activo
) { }

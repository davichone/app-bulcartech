package com.bulcartech.web.api.android.inventario.dto;

import java.util.List;

public record AndroidInventarioProductoFormOptionsResponse(
        List<CategoriaOption> categorias,
        List<UnidadMedidaOption> unidadesMedida
) {
    public record CategoriaOption(Long id, String nombre, String tipo) { }
    public record UnidadMedidaOption(Long id, String codigo, String nombre) { }
}

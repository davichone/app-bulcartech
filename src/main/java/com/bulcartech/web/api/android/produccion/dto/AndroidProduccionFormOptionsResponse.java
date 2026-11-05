package com.bulcartech.web.api.android.produccion.dto;

import java.util.List;

public record AndroidProduccionFormOptionsResponse(
        List<AlmacenOption> almacenes,
        List<ResponsableOption> responsables,
        List<ProductoOption> productosTerminados,
        List<ProductoOption> insumos
) {
    public record AlmacenOption(Long id, String codigo, String nombre) { }
    public record ResponsableOption(Long id, String nombre) { }
    public record ProductoOption(Long id, String codigo, String nombre, String unidadMedida) { }
}

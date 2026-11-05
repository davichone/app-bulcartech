package com.bulcartech.web.api.android.extraccion.dto;

import java.util.List;

public record AndroidExtraccionFormOptionsResponse(
        List<CanteraOption> canteras,
        List<AlmacenOption> almacenes,
        List<ProductoOption> productos,
        List<OperadorOption> operadores,
        List<MaquinaOption> maquinas
) {
    public record CanteraOption(Long id, String nombre) { }
    public record AlmacenOption(Long id, String codigo, String nombre) { }
    public record ProductoOption(Long id, String codigo, String nombre, String unidad) { }
    public record OperadorOption(Long id, String nombre) { }
    public record MaquinaOption(Long id, String codigo, String nombre) { }
}

package com.bulcartech.web.dto.inventario;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ProductoForm {
    private Long id;

    @NotBlank(message = "El código es obligatorio")
    @Size(max = 30)
    private String codigo;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 150)
    private String nombre;

    @NotNull(message = "Seleccione una categoría")
    private Long categoriaId;

    @NotNull(message = "Seleccione una unidad de medida")
    private Long unidadMedidaId;

    private Boolean activo = true;

}

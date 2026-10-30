package com.bulcartech.web.dto.inventario;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ProductoForm {
    private org.springframework.web.multipart.MultipartFile imagen;
    @Positive(message = "Seleccione un registro válido")
    private Long id;

    @NotBlank(message = "El código es obligatorio")
    @Size(max = 30)
    @Pattern(regexp = "[\\p{L}\\p{N}._/\\-]+", message = "Use letras, números, puntos, guiones o barras en el código")
    private String codigo;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 150)
    private String nombre;

    @NotNull(message = "Seleccione una categoría")
    @Positive(message = "Seleccione un registro válido")
    private Long categoriaId;

    @NotNull(message = "Seleccione una unidad de medida")
    @Positive(message = "Seleccione un registro válido")
    private Long unidadMedidaId;

    @NotNull(message = "Indique si el producto está activo")
    private Boolean activo = true;

}

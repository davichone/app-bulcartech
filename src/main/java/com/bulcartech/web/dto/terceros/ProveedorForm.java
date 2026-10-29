package com.bulcartech.web.dto.terceros;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProveedorForm extends PersonaForm {

    @Positive(message = "Seleccione un registro válido")
    private Long proveedorId;
    @NotBlank(message = "La categoría es obligatoria")
    @Size(max = 50)
    private String categoria;

}

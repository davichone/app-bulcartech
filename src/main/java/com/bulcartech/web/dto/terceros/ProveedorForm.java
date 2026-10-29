package com.bulcartech.web.dto.terceros;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProveedorForm extends PersonaForm {

    private Long proveedorId;
    @NotBlank(message = "La categoría es obligatoria")
    @Size(max = 50)
    private String categoria;

}

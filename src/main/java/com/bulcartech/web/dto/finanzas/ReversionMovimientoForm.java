package com.bulcartech.web.dto.finanzas;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReversionMovimientoForm {
    @NotBlank(message = "Ingrese el motivo de la reversión")
    @Size(max = 1000, message = "El motivo no puede superar 1000 caracteres")
    private String observaciones;
}

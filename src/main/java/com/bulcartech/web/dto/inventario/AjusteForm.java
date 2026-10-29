package com.bulcartech.web.dto.inventario;

import jakarta.validation.constraints.*;
import jakarta.validation.Valid;
import lombok.Getter;
import lombok.Setter;

import java.util.*;

@Getter
@Setter
public class AjusteForm {
    @NotNull
    @Positive(message = "Seleccione un registro válido")
    private Long almacenId;
    @NotBlank
    @Size(max = 100)
    private String motivo;
    @Size(max = 1000)
    private String observaciones;
    @Valid
    @Size(min = 1)
    @NotEmpty(message = "Agregue al menos un detalle")
    private List<@NotNull(message = "El detalle no puede estar vacío") AjusteItemForm> detalles = new ArrayList<>(List.of(new AjusteItemForm()));

}

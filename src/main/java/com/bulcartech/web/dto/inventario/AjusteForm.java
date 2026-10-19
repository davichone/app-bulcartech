package com.bulcartech.web.dto.inventario;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.util.*;

@Getter
@Setter
public class AjusteForm {
    @NotNull
    private Long almacenId;
    @NotBlank
    @Size(max = 100)
    private String motivo;
    @Size(max = 1000)
    private String observaciones;
    @Valid
    @Size(min = 1)
    private List<AjusteItemForm> detalles = new ArrayList<>(List.of(new AjusteItemForm()));

}

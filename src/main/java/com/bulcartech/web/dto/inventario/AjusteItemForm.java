package com.bulcartech.web.dto.inventario;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class AjusteItemForm {
    @NotNull
    private Long productoId;
    @NotBlank
    private String naturaleza;
    @NotNull
    @DecimalMin("0.001")
    private BigDecimal cantidad;
}

package com.bulcartech.web.dto.comercial;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class CompraItemForm {
    @NotNull
    private Long productoId;
    @NotNull
    @DecimalMin("0.001")
    private BigDecimal cantidad;
    @NotNull
    @DecimalMin("0.0001")
    private BigDecimal precioFinalUnitario;
}

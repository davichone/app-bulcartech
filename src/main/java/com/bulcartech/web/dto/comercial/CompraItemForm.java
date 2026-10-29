package com.bulcartech.web.dto.comercial;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class CompraItemForm {
    @NotNull
    @Positive(message = "Seleccione un registro válido")
    private Long productoId;
    @NotNull
    @DecimalMin("0.001")
    @Digits(integer = 11, fraction = 3, message = "El valor admite hasta 11 enteros y 3 decimales")
    private BigDecimal cantidad;
    @NotNull
    @DecimalMin("0.0001")
    @Digits(integer = 6, fraction = 4, message = "El valor admite hasta 6 enteros y 4 decimales")
    private BigDecimal precioFinalUnitario;
}

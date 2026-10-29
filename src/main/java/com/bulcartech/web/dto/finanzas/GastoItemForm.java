package com.bulcartech.web.dto.finanzas;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class GastoItemForm {
    @NotBlank
    @Size(max = 200)
    private String descripcion;

    @NotNull
    @DecimalMin("0.01")
    @Digits(integer = 8, fraction = 2, message = "El valor admite hasta 8 enteros y 2 decimales")
    private BigDecimal cantidad = BigDecimal.ONE;

    @NotNull
    @DecimalMin("0.01")
    @Digits(integer = 10, fraction = 2, message = "El valor admite hasta 10 enteros y 2 decimales")
    private BigDecimal importeTotalLinea;
}

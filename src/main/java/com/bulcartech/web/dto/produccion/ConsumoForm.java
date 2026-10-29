package com.bulcartech.web.dto.produccion;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class ConsumoForm {
    @NotNull
    @Positive(message = "Seleccione un registro válido")
    private Long productoId;
    @NotNull
    @DecimalMin("0.001")
    @Digits(integer = 10, fraction = 3, message = "El consumo admite hasta 10 enteros y 3 decimales")
    private BigDecimal cantidad;

}

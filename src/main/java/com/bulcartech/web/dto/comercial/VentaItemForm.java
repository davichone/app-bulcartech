package com.bulcartech.web.dto.comercial;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Getter
@Setter
public class VentaItemForm {
    @NotNull
    @Positive(message = "Seleccione un registro válido")
    private Long productoId;

    @NotNull
    @DecimalMin("0.001")
    @Digits(integer = 9, fraction = 3, message = "El valor admite hasta 9 enteros y 3 decimales")
    private BigDecimal cantidad;

    // Precio final unitario, incluido IGV.
    @NotNull
    @DecimalMin("0.01")
    @Digits(integer = 8, fraction = 2, message = "El valor admite hasta 8 enteros y 2 decimales")
    private BigDecimal precioFinalUnitario;
}

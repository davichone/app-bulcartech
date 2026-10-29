package com.bulcartech.web.dto.extraccion;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Getter
@Setter
public class ExtraccionDetalleForm {
    @NotNull(message = "Selecciona un producto")
    private Long productoId;

    @NotNull(message = "Ingresa la cantidad")
    @DecimalMin(value = "0.001", message = "La cantidad debe ser mayor que cero")
    @Digits(integer = 11, fraction = 3, message = "La cantidad admite hasta 11 enteros y 3 decimales")
    private BigDecimal cantidad;

}

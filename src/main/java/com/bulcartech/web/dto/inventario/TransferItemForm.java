package com.bulcartech.web.dto.inventario;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class TransferItemForm {

    @NotNull(message = "Seleccione un producto")
    @Positive(message = "Seleccione un registro válido")
    private Long productoId;
    @NotNull(message = "Ingrese la cantidad")
    @DecimalMin(value = "0.001", message = "La cantidad debe ser mayor que cero")
    @Digits(integer = 11, fraction = 3, message = "El valor admite hasta 11 enteros y 3 decimales")
    private BigDecimal cantidad;
}

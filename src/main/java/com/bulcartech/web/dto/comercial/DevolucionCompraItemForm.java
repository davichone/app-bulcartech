package com.bulcartech.web.dto.comercial;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class DevolucionCompraItemForm {
    @NotNull(message = "Seleccione el detalle de compra")
    @Positive(message = "Seleccione un registro válido")
    private Long compraDetalleId;
    @DecimalMin(value = "0", message = "La cantidad no puede ser negativa")
    @Digits(integer = 11, fraction = 3, message = "El valor admite hasta 11 enteros y 3 decimales")
    private BigDecimal cantidad;
}

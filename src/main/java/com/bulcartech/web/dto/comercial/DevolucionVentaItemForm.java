package com.bulcartech.web.dto.comercial;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
public class DevolucionVentaItemForm {
    @NotNull(message = "Seleccione el detalle de venta")
    @Positive(message = "Seleccione un registro válido")
    private Long ventaDetalleId;
    @DecimalMin(value = "0", message = "La cantidad no puede ser negativa")
    @Digits(integer = 11, fraction = 3, message = "El valor admite hasta 11 enteros y 3 decimales")
    private BigDecimal cantidad;
}

package com.bulcartech.web.dto.comercial;

import jakarta.validation.constraints.DecimalMin;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
public class DevolucionVentaItemForm {
    private Long ventaDetalleId;
    @DecimalMin(value = "0", message = "La cantidad no puede ser negativa")
    private BigDecimal cantidad;
}

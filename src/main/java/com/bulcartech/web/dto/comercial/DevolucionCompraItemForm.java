package com.bulcartech.web.dto.comercial;

import jakarta.validation.constraints.DecimalMin;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class DevolucionCompraItemForm {
    private Long compraDetalleId;
    @DecimalMin(value = "0", message = "La cantidad no puede ser negativa")
    private BigDecimal cantidad;
}

package com.bulcartech.web.dto.comercial;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class DevolucionCompraItemForm {
    private Long compraDetalleId;
    private BigDecimal cantidad;
}

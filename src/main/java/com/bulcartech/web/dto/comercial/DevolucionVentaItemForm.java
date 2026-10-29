package com.bulcartech.web.dto.comercial;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
public class DevolucionVentaItemForm {
    private Long ventaDetalleId;
    private BigDecimal cantidad;
}

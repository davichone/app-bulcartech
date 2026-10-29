package com.bulcartech.web.dto.produccion;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class ConsumoForm {
    @NotNull
    private Long productoId;
    @NotNull
    @DecimalMin("0.0001")
    private BigDecimal cantidad;

}

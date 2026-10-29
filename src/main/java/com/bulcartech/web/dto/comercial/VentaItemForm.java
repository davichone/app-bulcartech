package com.bulcartech.web.dto.comercial;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Getter
@Setter
public class VentaItemForm {
    @NotNull
    private Long productoId;

    @NotNull
    @DecimalMin("0.001")
    private BigDecimal cantidad;

    // Precio final unitario, incluido IGV.
    @NotNull
    @DecimalMin("0.01")
    private BigDecimal precioFinalUnitario;
}

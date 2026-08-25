package com.bulcartech.web.dto.finanzas;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Getter @Setter
public class GastoItemForm {
    @NotBlank
    @Size(max = 200)
    private String descripcion;

    @NotNull
    @DecimalMin("0.01")
    private BigDecimal cantidad = BigDecimal.ONE;

    // Monto final de la línea, no precio unitario.
    @NotNull
    @DecimalMin("0.01")
    private BigDecimal monto;
}

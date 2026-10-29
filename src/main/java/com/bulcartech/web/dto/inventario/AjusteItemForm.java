package com.bulcartech.web.dto.inventario;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class AjusteItemForm {
    @NotNull
    @Positive(message = "Seleccione un registro válido")
    private Long productoId;
    @NotBlank
    @Pattern(regexp = "entrada|salida", message = "Seleccione entrada o salida")
    private String naturaleza;
    @NotNull
    @DecimalMin("0.001")
    @Digits(integer = 11, fraction = 3, message = "El valor admite hasta 11 enteros y 3 decimales")
    private BigDecimal cantidad;
}

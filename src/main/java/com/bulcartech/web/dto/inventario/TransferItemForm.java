package com.bulcartech.web.dto.inventario;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class TransferItemForm {

    @NotNull(message = "Seleccione un producto")
    private Long productoId;
    @NotNull(message = "Ingrese la cantidad")
    @DecimalMin(value = "0.001", message = "La cantidad debe ser mayor que cero")
    private BigDecimal cantidad;
}

package com.bulcartech.web.dto.finanzas;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class PagoCuentaPorCobrarForm {
    @NotNull(message = "Seleccione una cuenta financiera")
    @Positive(message = "Seleccione un registro válido")
    private Long cuentaFinancieraId;
    @NotNull(message = "Ingrese el monto")
    @DecimalMin(value = "0.01", message = "El monto debe ser mayor que cero")
    @Digits(integer = 10, fraction = 2, message = "El valor admite hasta 10 enteros y 2 decimales")
    private BigDecimal monto;

    @NotNull(message = "Seleccione la fecha")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @PastOrPresent(message = "La fecha de la operación no puede ser futura")
    private LocalDate fecha;
}

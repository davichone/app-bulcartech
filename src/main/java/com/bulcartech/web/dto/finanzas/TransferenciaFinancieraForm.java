package com.bulcartech.web.dto.finanzas;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@com.bulcartech.web.validation.ValidForm
public class TransferenciaFinancieraForm {
    @NotNull(message = "Seleccione la cuenta de origen")
    @Positive(message = "Seleccione un registro válido")
    private Long cuentaOrigenId;
    @NotNull(message = "Seleccione la cuenta de destino")
    @Positive(message = "Seleccione un registro válido")
    private Long cuentaDestinoId;
    @NotNull(message = "Seleccione el almacén responsable")
    @Positive(message = "Seleccione un registro válido")
    private Long almacenId;
    @NotNull(message = "Ingrese el monto")
    @DecimalMin(value = "0.01", message = "El monto debe ser mayor que cero")
    @Digits(integer = 10, fraction = 2, message = "El valor admite hasta 10 enteros y 2 decimales")
    private BigDecimal monto;
    @NotNull(message = "Seleccione la fecha")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @PastOrPresent(message = "La fecha de la operación no puede ser futura")
    private LocalDate fecha;
    @Size(max = 1000, message = "Las observaciones no pueden superar 1000 caracteres")
    private String observaciones;
}

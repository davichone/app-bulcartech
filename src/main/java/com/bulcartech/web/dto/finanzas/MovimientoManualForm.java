package com.bulcartech.web.dto.finanzas;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class MovimientoManualForm {
    @NotNull(message = "Seleccione una cuenta financiera")
    @Positive(message = "Seleccione un registro válido")
    private Long cuentaFinancieraId;
    @NotNull(message = "Seleccione el almacén responsable")
    @Positive(message = "Seleccione un registro válido")
    private Long almacenId;
    @NotBlank(message = "Seleccione el tipo de movimiento")
    @Pattern(regexp = "ingreso|egreso", message = "El tipo de movimiento no es válido")
    private String tipoMovimiento;
    @NotBlank(message = "Ingrese el concepto")
    @Size(max = 200, message = "El concepto no puede superar 200 caracteres")
    private String concepto;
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

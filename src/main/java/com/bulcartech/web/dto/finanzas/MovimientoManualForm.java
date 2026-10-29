package com.bulcartech.web.dto.finanzas;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class MovimientoManualForm {
    @NotNull(message = "Seleccione una cuenta financiera")
    private Long cuentaFinancieraId;
    private Long almacenId;
    @NotBlank(message = "Seleccione el tipo de movimiento")
    @Pattern(regexp = "ingreso|egreso", message = "El tipo de movimiento no es válido")
    private String tipoMovimiento;
    @NotBlank(message = "Ingrese el concepto")
    @Size(max = 200, message = "El concepto no puede superar 200 caracteres")
    private String concepto;
    @NotNull(message = "Ingrese el monto")
    @DecimalMin(value = "0.01", message = "El monto debe ser mayor que cero")
    private BigDecimal monto;
    @NotNull(message = "Seleccione la fecha")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fecha;
    @Size(max = 1000, message = "Las observaciones no pueden superar 1000 caracteres")
    private String observaciones;
}

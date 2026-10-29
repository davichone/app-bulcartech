package com.bulcartech.web.dto.finanzas;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class TransferenciaFinancieraForm {
    @NotNull(message = "Seleccione la cuenta de origen")
    private Long cuentaOrigenId;
    @NotNull(message = "Seleccione la cuenta de destino")
    private Long cuentaDestinoId;
    private Long almacenId;
    @NotNull(message = "Ingrese el monto")
    @DecimalMin(value = "0.01", message = "El monto debe ser mayor que cero")
    private BigDecimal monto;
    @NotNull(message = "Seleccione la fecha")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fecha;
    @Size(max = 1000, message = "Las observaciones no pueden superar 1000 caracteres")
    private String observaciones;
}

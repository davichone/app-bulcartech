package com.bulcartech.web.dto.finanzas;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Getter
@Setter
public class ConfirmacionGastoForm {

    @Positive(message = "Seleccione un registro válido")
    private Long cuentaFinancieraId;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaVencimiento;
}

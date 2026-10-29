package com.bulcartech.web.dto.comercial;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Getter
@Setter
public class AnulacionConfirmadaForm {
    @NotNull(message = "Seleccione la fecha de anulación")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @PastOrPresent(message = "La fecha de la operación no puede ser futura")
    private LocalDate fecha = LocalDate.now();
    @NotBlank(message = "Ingrese el motivo de anulación")
    @Size(max = 200, message = "El motivo no puede superar 200 caracteres")
    private String motivo;
    @Positive(message = "Seleccione un registro válido")
    private Long cuentaFinancieraId;
}

package com.bulcartech.web.dto.comercial;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Getter
@Setter
public class AnulacionConfirmadaForm {
    @NotNull(message = "Seleccione la fecha de anulación")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fecha = LocalDate.now();
    @NotBlank(message = "Ingrese el motivo de anulación")
    @Size(max = 200, message = "El motivo no puede superar 200 caracteres")
    private String motivo;
    private Long cuentaFinancieraId;
}

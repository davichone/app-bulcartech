package com.bulcartech.web.dto.comercial;

import jakarta.validation.constraints.*;
import jakarta.validation.Valid;
import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.*;

@Getter
@Setter
public class DevolucionVentaForm {
    @NotNull(message = "No se encontró la venta asociada")
    @Positive(message = "Seleccione un registro válido")
    private Long ventaId;
    @NotNull(message = "Seleccione la fecha")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @PastOrPresent(message = "La fecha de la operación no puede ser futura")
    private LocalDate fecha = LocalDate.now();
    @NotBlank(message = "Ingrese el motivo de la devolución")
    @Size(max = 200, message = "El motivo no puede superar 200 caracteres")
    private String motivo;
    @Positive(message = "Seleccione un registro válido")
    private Long cuentaFinancieraId;
    @Size(max = 1000, message = "Las observaciones no pueden superar 1000 caracteres")
    private String observaciones;
    @NotEmpty(message = "La devolución debe incluir al menos un producto")
    @Valid
    private List<@NotNull(message = "El detalle no puede estar vacío") DevolucionVentaItemForm> detalles = new ArrayList<>();
}

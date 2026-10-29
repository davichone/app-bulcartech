package com.bulcartech.web.dto.comercial;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.*;

@Getter
@Setter
public class DevolucionVentaForm {
    @NotNull(message = "No se encontró la venta asociada")
    private Long ventaId;
    @NotNull(message = "Seleccione la fecha")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fecha = LocalDate.now();
    @NotBlank(message = "Ingrese el motivo de la devolución")
    @Size(max = 200, message = "El motivo no puede superar 200 caracteres")
    private String motivo;
    private Long cuentaFinancieraId;
    @Size(max = 1000, message = "Las observaciones no pueden superar 1000 caracteres")
    private String observaciones;
    @NotEmpty(message = "La devolución debe incluir al menos un producto")
    @Valid
    private List<DevolucionVentaItemForm> detalles = new ArrayList<>();
}

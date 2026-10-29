package com.bulcartech.web.dto.comercial;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.*;

@Getter
@Setter
public class DevolucionCompraForm {
    @NotNull(message = "No se encontró la compra asociada")
    private Long compraId;
    @NotNull(message = "Seleccione la fecha")
    private LocalDate fecha = LocalDate.now();
    @NotBlank(message = "Ingrese el motivo de la devolución")
    @Size(max = 200, message = "El motivo no puede superar 200 caracteres")
    private String motivo;
    private Long cuentaFinancieraId;
    @Size(max = 1000, message = "Las observaciones no pueden superar 1000 caracteres")
    private String observaciones;
    @NotEmpty(message = "La devolución debe incluir al menos un producto")
    @Valid
    private List<DevolucionCompraItemForm> detalles = new ArrayList<>();
}

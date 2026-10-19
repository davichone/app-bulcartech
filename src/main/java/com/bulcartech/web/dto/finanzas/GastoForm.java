package com.bulcartech.web.dto.finanzas;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.*;

@Getter
@Setter
public class GastoForm {
    @NotNull
    private Long categoriaGastoId;
    @NotNull
    private Long almacenId;
    private Long responsableId;
    private Long proveedorId;

    @NotNull
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fecha = LocalDate.now();

    @Size(max = 20)
    private String tipoDocumento;
    @Size(max = 20)
    private String numeroDocumento;

    @NotBlank
    @Pattern(regexp = "contado|credito")
    private String formaPago = "contado";

    private String observaciones;
    private boolean guardarPendiente;
    private Long cuentaFinancieraId;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaVencimiento;

    @Valid
    @Size(min = 1, message = "El gasto debe tener al menos un detalle")
    private List<GastoItemForm> detalles = new ArrayList<>(List.of(new GastoItemForm()));
}

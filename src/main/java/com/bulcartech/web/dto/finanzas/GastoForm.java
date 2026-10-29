package com.bulcartech.web.dto.finanzas;

import jakarta.validation.constraints.*;
import jakarta.validation.Valid;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.*;

@Getter
@Setter
@com.bulcartech.web.validation.ValidForm
public class GastoForm {
    @NotNull
    @Positive(message = "Seleccione un registro válido")
    private Long categoriaGastoId;
    @NotNull
    @Positive(message = "Seleccione un registro válido")
    private Long almacenId;
    @Positive(message = "Seleccione un registro válido")
    private Long responsableId;
    @Positive(message = "Seleccione un registro válido")
    private Long proveedorId;

    @NotNull
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @PastOrPresent(message = "La fecha de la operación no puede ser futura")
    private LocalDate fecha = LocalDate.now();

    @Size(max = 20)
    private String tipoDocumento;
    @Size(max = 20)
    @Pattern(regexp = "[0-9]*", message = "El n?mero del comprobante solo admite d?gitos")
    private String numeroDocumento;

    @NotBlank
    @Pattern(regexp = "contado|credito")
    private String formaPago = "contado";

    @Size(max = 1000, message = "El campo admite hasta 1000 caracteres")
    private String observaciones;
    private boolean guardarPendiente;
    @Positive(message = "Seleccione un registro válido")
    private Long cuentaFinancieraId;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaVencimiento;

    @Valid
    @Size(min = 1, message = "El gasto debe tener al menos un detalle")
    @NotEmpty(message = "Agregue al menos un detalle")
    private List<@NotNull(message = "El detalle no puede estar vacío") GastoItemForm> detalles = new ArrayList<>(List.of(new GastoItemForm()));
}

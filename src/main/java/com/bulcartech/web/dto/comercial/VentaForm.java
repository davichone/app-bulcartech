package com.bulcartech.web.dto.comercial;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.*;

@Getter
@Setter
public class VentaForm {
    @NotNull
    private Long clienteId;

    @NotNull
    private Long almacenId;

    // this is an optional: la auditoría real se toma del usuario autenticado.
    private Long vendedorId;

    @NotNull
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fecha = LocalDate.now();

    @NotBlank
    @Pattern(regexp = "(?i)BOLETA|FACTURA", message = "Seleccione boleta o factura")
    private String tipoDocumento = "BOLETA";

    @Size(max = 10)
    private String serieDocumento;

    @Size(max = 20)
    private String numeroDocumento;

    @NotBlank
    @Pattern(regexp = "contado|credito")
    private String formaPago = "contado";

    private String observaciones;

    // se emite por defecto y el usuario puede conservarla como borrador pendiente.
    private boolean guardarPendiente;

    private Long cuentaFinancieraId;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaVencimiento;

    @Valid
    @Size(min = 1, message = "La venta debe tener al menos un producto")
    private List<VentaItemForm> detalles = new ArrayList<>(List.of(new VentaItemForm()));
}

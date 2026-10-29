package com.bulcartech.web.dto.comercial;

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
public class VentaForm {
    @NotNull
    @Positive(message = "Seleccione un registro válido")
    private Long clienteId;

    @NotNull
    @Positive(message = "Seleccione un registro válido")
    private Long almacenId;

    // this is an optional: la auditoría real se toma del usuario autenticado.
    @Positive(message = "Seleccione un registro válido")
    private Long vendedorId;

    @NotNull
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @PastOrPresent(message = "La fecha de la operación no puede ser futura")
    private LocalDate fecha = LocalDate.now();

    @NotBlank
    @Pattern(regexp = "(?i)BOLETA|FACTURA", message = "Seleccione boleta o factura")
    @Size(max = 20, message = "El campo admite hasta 20 caracteres")
    private String tipoDocumento = "BOLETA";

    @Size(max = 10)
    @Pattern(regexp = "[A-Za-z0-9-]*", message = "La serie solo admite letras, n?meros y guiones")
    private String serieDocumento;

    @Size(max = 20)
    @Pattern(regexp = "[0-9]*", message = "El n?mero del comprobante solo admite d?gitos")
    private String numeroDocumento;

    @NotBlank
    @Pattern(regexp = "contado|credito")
    private String formaPago = "contado";

    @Size(max = 1000, message = "El campo admite hasta 1000 caracteres")
    private String observaciones;

    // se emite por defecto y el usuario puede conservarla como borrador pendiente.
    private boolean guardarPendiente;

    @Positive(message = "Seleccione un registro válido")
    private Long cuentaFinancieraId;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaVencimiento;

    @Valid
    @Size(min = 1, message = "La venta debe tener al menos un producto")
    @NotEmpty(message = "Agregue al menos un detalle")
    private List<@NotNull(message = "El detalle no puede estar vacío") VentaItemForm> detalles = new ArrayList<>(List.of(new VentaItemForm()));
}

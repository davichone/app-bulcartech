package com.bulcartech.web.dto.comercial;

import jakarta.validation.constraints.*;
import jakarta.validation.Valid;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.*;

@Getter
@Setter
@com.bulcartech.web.validation.ValidForm
public class CompraForm {
    @NotNull
    @Positive(message = "Seleccione un registro válido")
    private Long proveedorId;
    @NotNull
    @Positive(message = "Seleccione un registro válido")
    private Long almacenId;
    @NotNull
    @Positive(message = "Seleccione un registro válido")
    private Long compradorId;
    @NotNull
    @PastOrPresent(message = "La fecha de la operación no puede ser futura")
    private LocalDate fecha = LocalDate.now();
    @Size(max = 20, message = "El campo admite hasta 20 caracteres")
    private String tipoDocumento;
    @Size(max = 10, message = "El campo admite hasta 10 caracteres")
    @Pattern(regexp = "[A-Za-z0-9-]*", message = "La serie solo admite letras, n?meros y guiones")
    private String serieDocumento;
    @Size(max = 20, message = "El campo admite hasta 20 caracteres")
    @Pattern(regexp = "[0-9]*", message = "El n?mero del comprobante solo admite d?gitos")
    private String numeroDocumento;
    @NotBlank
    @Pattern(regexp = "contado|credito", message = "Seleccione contado o crédito")
    private String formaPago = "contado";
    @Size(max = 1000, message = "El campo admite hasta 1000 caracteres")
    private String observaciones;
    @Valid
    @Size(min = 1)
    @NotEmpty(message = "Agregue al menos un detalle")
    private List<@NotNull(message = "El detalle no puede estar vacío") CompraItemForm> detalles = new ArrayList<>(List.of(new CompraItemForm()));

}

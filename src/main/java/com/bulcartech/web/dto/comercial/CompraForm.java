package com.bulcartech.web.dto.comercial;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.*;

@Getter
@Setter
public class CompraForm {
    @NotNull
    private Long proveedorId;
    @NotNull
    private Long almacenId;
    @NotNull
    private Long compradorId;
    @NotNull
    private LocalDate fecha = LocalDate.now();
    private String tipoDocumento;
    private String serieDocumento;
    private String numeroDocumento;
    @NotBlank
    private String formaPago = "contado";
    private String observaciones;
    @Valid
    @Size(min = 1)
    private List<CompraItemForm> detalles = new ArrayList<>(List.of(new CompraItemForm()));

}

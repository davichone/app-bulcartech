package com.bulcartech.web.dto.extraccion;

import jakarta.validation.constraints.*;
import jakarta.validation.Valid;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class ExtraccionForm {

    @NotNull
    @Positive(message = "Seleccione un registro válido")
    private Long canteraId;
    @NotNull
    @Positive(message = "Seleccione un registro válido")
    private Long almacenDestinoId;
    @Positive(message = "Seleccione un registro válido")
    private Long operadorId;
    @Positive(message = "Seleccione un registro válido")
    private Long maquinaId;
    @NotNull
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @PastOrPresent(message = "La fecha de la operación no puede ser futura")
    private LocalDate fecha = LocalDate.now();
    @Size(max = 1000)
    private String observaciones;
    @NotEmpty(message = "Agrega al menos un producto")
    @Valid
    private List<@NotNull(message = "El detalle no puede estar vacío") ExtraccionDetalleForm> detalles = new ArrayList<>(List.of(new ExtraccionDetalleForm()));
}

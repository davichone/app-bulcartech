package com.bulcartech.web.dto.extraccion;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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
    private Long canteraId;
    @NotNull
    private Long almacenDestinoId;
    private Long operadorId;
    private Long maquinaId;
    @NotNull
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fecha = LocalDate.now();
    @Size(max = 1000)
    private String observaciones;
    @NotEmpty(message = "Agrega al menos un producto")
    @Valid
    private List<ExtraccionDetalleForm> detalles = new ArrayList<>(List.of(new ExtraccionDetalleForm()));
}

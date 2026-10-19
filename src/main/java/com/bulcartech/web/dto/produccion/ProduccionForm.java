package com.bulcartech.web.dto.produccion;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.*;

@Getter
@Setter
public class ProduccionForm {

    @NotNull
    private Long almacenId;
    private Long responsableId;
    @NotNull
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fecha = LocalDate.now();
    @NotNull
    @DecimalMin(value = "0.01")
    private java.math.BigDecimal horas;
    @NotNull
    private Long productoId;
    @NotNull
    @Min(0)
    private Integer cantidadBuena = 0;
    @NotNull
    @Min(0)
    private Integer cantidadRechazada = 0;
    @Size(max = 200)
    private String motivoRechazo;
    @Size(max = 1000)
    private String observaciones;
    @Valid
    @Size(min = 1)
    private List<ConsumoForm> consumos = new ArrayList<>(List.of(new ConsumoForm()));

}

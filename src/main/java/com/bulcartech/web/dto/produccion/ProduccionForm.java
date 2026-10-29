package com.bulcartech.web.dto.produccion;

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
public class ProduccionForm {

    @NotNull
    @Positive(message = "Seleccione un registro válido")
    private Long almacenId;
    @Positive(message = "Seleccione un registro válido")
    private Long responsableId;
    @NotNull
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @PastOrPresent(message = "La fecha de la operación no puede ser futura")
    private LocalDate fecha = LocalDate.now();
    @NotNull
    @DecimalMin(value = "0.01")
    @DecimalMax(value = "24", message = "Las horas de una jornada no pueden superar 24")
    @Digits(integer = 2, fraction = 2, message = "El valor admite hasta 2 enteros y 2 decimales")
    private java.math.BigDecimal horas;
    @NotNull
    @Positive(message = "Seleccione un registro válido")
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
    @NotEmpty(message = "Agregue al menos un detalle")
    private List<@NotNull(message = "El detalle no puede estar vacío") ConsumoForm> consumos = new ArrayList<>(List.of(new ConsumoForm()));

}

package com.bulcartech.web.dto.inventario;

import jakarta.validation.constraints.*;
import jakarta.validation.Valid;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@com.bulcartech.web.validation.ValidForm
public class TransferForm {
    @NotNull(message = "Seleccione el almacén de origen")
    @Positive(message = "Seleccione un registro válido")
    private Long almacenOrigenId;

    @NotNull(message = "Seleccione el almacén de destino")
    @Positive(message = "Seleccione un registro válido")
    private Long almacenDestinoId;

    @Size(max = 1000, message = "La observación es demasiado extensa")
    private String observaciones;

    @Valid
    @Size(min = 1, message = "Agregue al menos un producto")
    @NotEmpty(message = "Agregue al menos un detalle")
    private List<@NotNull(message = "El detalle no puede estar vacío") TransferItemForm> detalles = new ArrayList<>(List.of(new TransferItemForm()));

}

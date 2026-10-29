package com.bulcartech.web.dto.inventario;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class TransferForm {
    @NotNull(message = "Seleccione el almacén de origen")
    private Long almacenOrigenId;

    @NotNull(message = "Seleccione el almacén de destino")
    private Long almacenDestinoId;

    @Size(max = 1000, message = "La observación es demasiado extensa")
    private String observaciones;

    @Valid
    @Size(min = 1, message = "Agregue al menos un producto")
    private List<TransferItemForm> detalles = new ArrayList<>(List.of(new TransferItemForm()));

}

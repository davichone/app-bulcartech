package com.bulcartech.web.dto.inventario;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;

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

    public Long getAlmacenOrigenId() { return almacenOrigenId; }
    public void setAlmacenOrigenId(Long almacenOrigenId) { this.almacenOrigenId = almacenOrigenId; }
    public Long getAlmacenDestinoId() { return almacenDestinoId; }
    public void setAlmacenDestinoId(Long almacenDestinoId) { this.almacenDestinoId = almacenDestinoId; }
    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
    public List<TransferItemForm> getDetalles() { return detalles; }
    public void setDetalles(List<TransferItemForm> detalles) { this.detalles = detalles; }
}

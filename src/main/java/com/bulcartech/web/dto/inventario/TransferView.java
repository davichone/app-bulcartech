package com.bulcartech.web.dto.inventario;

import com.bulcartech.web.entities.inventario.TransferenciaAlmacen;
import com.bulcartech.web.entities.inventario.TransferenciaDetalle;

import java.util.List;

public record TransferView(TransferenciaAlmacen transferencia, List<TransferenciaDetalle> detalles)
{
}

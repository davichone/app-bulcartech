package com.bulcartech.web.dto.inventario;

import com.bulcartech.web.entities.inventario.TransferenciaAlmacen;
import com.bulcartech.web.entities.inventario.TransferenciaDetalle;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Map;

public record TransferPage(Page<TransferenciaAlmacen> transfers,
                           Map<Long, List<TransferenciaDetalle>> details) {
}

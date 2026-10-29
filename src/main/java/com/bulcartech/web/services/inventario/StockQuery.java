package com.bulcartech.web.services.inventario;

import com.bulcartech.web.dto.inventario.StockViewRow;
import com.bulcartech.web.entities.general.Almacen;
import java.util.List;

/** Inventory reads shared by the screen and reports. */
public interface StockQuery {
    List<Almacen> activeWarehouses();
    List<StockViewRow> consolidatedStock(String search);
}

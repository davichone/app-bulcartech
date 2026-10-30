package com.bulcartech.web.services.inventario;

import com.bulcartech.web.dto.inventario.StockViewRow;
import com.bulcartech.web.entities.general.Almacen;
import java.util.List;


public interface StockQuery {
    List<Almacen> activeWarehouses();
    List<StockViewRow> consolidatedStock(String search);
}

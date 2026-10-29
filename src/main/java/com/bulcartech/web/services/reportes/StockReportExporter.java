package com.bulcartech.web.services.reportes;

import com.bulcartech.web.dto.inventario.StockViewRow;
import com.bulcartech.web.entities.general.Almacen;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

/** Report formats can be added without changing inventory calculations. */
public interface StockReportExporter {
    void write(List<Almacen> warehouses, List<StockViewRow> rows, OutputStream output) throws IOException;
}

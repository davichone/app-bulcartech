package com.bulcartech.web.services.reportes;

import com.bulcartech.web.dto.inventario.StockViewRow;
import com.bulcartech.web.entities.general.Almacen;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

@Component
public class ExcelStockReportExporter implements StockReportExporter {
    @Override
    public void write(List<Almacen> warehouses, List<StockViewRow> rows, OutputStream output) throws IOException {
        try (var workbook = new XSSFWorkbook()) {
            var sheet = workbook.createSheet("Stock");
            Row header = sheet.createRow(0);
            text(header, 0, "Codigo");
            text(header, 1, "Producto");
            text(header, 2, "Unidad");
            for (int i = 0; i < warehouses.size(); i++) text(header, 3 + i, warehouses.get(i).getNombre());
            text(header, 3 + warehouses.size(), "Total");
            int index = 1;
            for (StockViewRow stock : rows) {
                Row row = sheet.createRow(index++);
                text(row, 0, stock.producto().getCodigo());
                text(row, 1, stock.producto().getNombre());
                text(row, 2, stock.producto().getUnidadMedida().getCodigo());
                // Excel numbers have only 15 significant digits. Text preserves the exact inventory quantity.
                for (int i = 0; i < warehouses.size(); i++) {
                    text(row, 3 + i, stock.cantidadEn(warehouses.get(i).getId()).toPlainString());
                }
                text(row, 3 + warehouses.size(), stock.total().toPlainString());
            }
            sheet.createFreezePane(3, 1);
            sheet.setColumnWidth(0, 20 * 256);
            sheet.setColumnWidth(1, 36 * 256);
            sheet.setDefaultColumnWidth(20);
            workbook.write(output);
        }
    }

    private void text(Row row, int column, String value) {
        // Never interpret product names/codes as spreadsheet formulas.
        row.createCell(column).setCellValue(value == null ? "" : value);
    }
}

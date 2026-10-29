package com.bulcartech.web.services.reportes;

import com.bulcartech.web.dto.inventario.StockViewRow;
import com.bulcartech.web.entities.general.Almacen;
import com.bulcartech.web.entities.general.UnidadMedida;
import com.bulcartech.web.entities.inventario.Producto;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class ExcelStockReportExporterTest {
    @Test void exportsExactDecimalsWarehouseBreakdownAndUntrustedTextAsText() throws Exception {
        Producto product = new Producto(); product.setCodigo("=1+1"); product.setNombre("Arena fina");
        UnidadMedida unit = new UnidadMedida(); unit.setCodigo("m3"); product.setUnidadMedida(unit);
        Almacen warehouse = new Almacen(); warehouse.setId(5L); warehouse.setNombre("Principal");
        var amount = new BigDecimal("123456789012345678.123456");
        var row = new StockViewRow(product, Map.of(5L, amount), amount);
        var output = new ByteArrayOutputStream();
        new ExcelStockReportExporter().write(List.of(warehouse), List.of(row), output);
        try (var workbook = new XSSFWorkbook(new ByteArrayInputStream(output.toByteArray()))) {
            var sheet = workbook.getSheetAt(0);
            assertEquals("Stock", sheet.getSheetName());
            assertEquals("Principal", sheet.getRow(0).getCell(3).getStringCellValue());
            var data = sheet.getRow(1);
            assertEquals(CellType.STRING, data.getCell(0).getCellType());
            assertEquals("=1+1", data.getCell(0).getStringCellValue());
            assertEquals("Arena fina", data.getCell(1).getStringCellValue());
            assertEquals("m3", data.getCell(2).getStringCellValue());
            assertEquals(amount.toPlainString(), data.getCell(3).getStringCellValue());
            assertEquals(amount.toPlainString(), data.getCell(4).getStringCellValue());
        }
    }

    @Test void emptyInventoryStillProducesAValidWorkbookWithHeaders() throws Exception {
        var output = new ByteArrayOutputStream();
        new ExcelStockReportExporter().write(List.of(), List.of(), output);
        try (var workbook = new XSSFWorkbook(new ByteArrayInputStream(output.toByteArray()))) {
            var sheet = workbook.getSheetAt(0);
            assertEquals(0, sheet.getLastRowNum());
            assertEquals("Total", sheet.getRow(0).getCell(3).getStringCellValue());
        }
    }
}

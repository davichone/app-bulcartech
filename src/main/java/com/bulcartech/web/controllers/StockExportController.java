package com.bulcartech.web.controllers;

import com.bulcartech.web.services.inventario.StockQuery;
import com.bulcartech.web.services.reportes.StockReportExporter;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.io.IOException;

@Controller
public class StockExportController {
    private final StockQuery stock;
    private final StockReportExporter exporter;

    public StockExportController(StockQuery stock, StockReportExporter exporter) {
        this.stock = stock;
        this.exporter = exporter;
    }

    @GetMapping("/inventario/stock/exportar.xlsx")
    public void export(@RequestParam(defaultValue = "") String search, HttpServletResponse response) throws IOException {
        var warehouses = stock.activeWarehouses();
        var rows = stock.consolidatedStock(search);
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=\"stock.xlsx\"");
        response.setHeader("Cache-Control", "no-store");
        exporter.write(warehouses, rows, response.getOutputStream());
    }
}

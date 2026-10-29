package com.bulcartech.web.controllers;

import com.bulcartech.web.services.inventario.StockQuery;
import com.bulcartech.web.services.reportes.StockReportExporter;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.io.OutputStream;
import java.util.List;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class StockExportControllerTest {
    @Test void exportsTheRequestedSearchWithDownloadHeaders() throws Exception {
        var query = mock(StockQuery.class);
        var exporter = mock(StockReportExporter.class);
        when(query.activeWarehouses()).thenReturn(List.of());
        when(query.consolidatedStock("arena")).thenReturn(List.of());
        doAnswer(call -> {
            call.<OutputStream>getArgument(2).write(new byte[]{1, 2, 3});
            return null;
        }).when(exporter).write(eq(List.of()), eq(List.of()), any());
        var mvc = MockMvcBuilders.standaloneSetup(new StockExportController(query, exporter)).build();
        mvc.perform(get("/inventario/stock/exportar.xlsx").param("search", "arena"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .andExpect(header().string("Content-Disposition", "attachment; filename=\"stock.xlsx\""))
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(content().bytes(new byte[]{1, 2, 3}));
        verify(query).consolidatedStock("arena");
        verify(exporter).write(eq(List.of()), eq(List.of()), any());
    }
}

package com.bulcartech.web.services.inventario;

import com.bulcartech.web.entities.general.Almacen;
import com.bulcartech.web.entities.inventario.Producto;
import com.bulcartech.web.entities.inventario.StockAlmacen;
import com.bulcartech.web.repositories.*;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class StockServiceTest {
    private final AlmacenRepository warehouses = mock(AlmacenRepository.class);
    private final ProductoRepository products = mock(ProductoRepository.class);
    private final StockAlmacenRepository stocks = mock(StockAlmacenRepository.class);
    private final StockService service = new StockService(warehouses, products, stocks);

    @Test void consolidatesWarehousesWithoutLosingDecimalPrecisionAndIncludesProductsWithoutStock() {
        Producto product = new Producto(); product.setId(1L);
        Producto empty = new Producto(); empty.setId(2L);
        when(products.search("arena")).thenReturn(List.of(product, empty));
        when(stocks.findAllByProductoIdIn(List.of(1L, 2L))).thenReturn(List.of(
                stock(product, 10L, "0.10"), stock(product, 20L, "0.20")));
        var rows = service.consolidatedStock("  arena  ");
        assertEquals(2, rows.size());
        assertEquals(new BigDecimal("0.30"), rows.getFirst().total());
        assertEquals(new BigDecimal("0.10"), rows.getFirst().cantidadEn(10L));
        assertEquals(BigDecimal.ZERO, rows.getFirst().cantidadEn(99L));
        assertEquals(BigDecimal.ZERO, rows.get(1).total());
    }

    @Test void emptySearchDoesNotReadStocksWhenThereAreNoProducts() {
        when(products.search("")).thenReturn(List.of());
        assertTrue(service.consolidatedStock(null).isEmpty());
        verifyNoInteractions(stocks);
    }

    private StockAlmacen stock(Producto product, Long warehouseId, String quantity) {
        Almacen warehouse = new Almacen(); warehouse.setId(warehouseId);
        StockAlmacen stock = new StockAlmacen(); stock.setProducto(product);
        stock.setAlmacen(warehouse); stock.setCantidad(new BigDecimal(quantity));
        return stock;
    }
}

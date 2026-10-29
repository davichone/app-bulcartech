package com.bulcartech.web.services.inventario;

import com.bulcartech.web.dto.inventario.StockMovementCommand;
import com.bulcartech.web.entities.general.Almacen;
import com.bulcartech.web.entities.inventario.*;
import com.bulcartech.web.repositories.*;
import com.bulcartech.web.security.CurrentUserService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import java.math.BigDecimal;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class StockMovementServiceTest {
    private final AlmacenRepository warehouses = mock(AlmacenRepository.class);
    private final ProductoRepository products = mock(ProductoRepository.class);
    private final StockAlmacenRepository stocks = mock(StockAlmacenRepository.class);
    private final TipoMovimientoInventarioRepository types = mock(TipoMovimientoInventarioRepository.class);
    private final KardexInventarioRepository kardex = mock(KardexInventarioRepository.class);
    private final CurrentUserService user = mock(CurrentUserService.class);
    private final StockMovementService service = new StockMovementService(warehouses, products, stocks, types, kardex, user);

    @Test void rejectsInvalidQuantityBeforeReadingOrWritingData() {
        assertThrows(InventoryBusinessException.class, () -> service.register(command("0")));
        verifyNoInteractions(warehouses, products, stocks, types, kardex, user);
    }

    @Test void rejectsPrecisionLossBeforeAnyWrite() {
        assertThrows(InventoryBusinessException.class, () -> service.register(command("0.0001")));
        verifyNoInteractions(warehouses, products, stocks, types, kardex, user);
    }

    @Test void unitsCannotBeFractioned() {
        prepare("entrada", "2.00");
        var product = products.findByIdForUpdate(2L).orElseThrow();
        var unit = new com.bulcartech.web.entities.general.UnidadMedida(); unit.setCodigo("UND"); product.setUnidadMedida(unit);
        assertThrows(InventoryBusinessException.class, () -> service.register(command("0.5")));
        verify(stocks, never()).save(any());
        verifyNoInteractions(kardex);
    }

    @Test void insufficientStockDoesNotWriteStockOrKardex() {
        prepare("salida", "2.00");
        assertThrows(InventoryBusinessException.class, () -> service.register(command("2.01")));
        verify(stocks, never()).save(any());
        verifyNoInteractions(kardex, user);
    }

    @Test void entryUpdatesStockAndRecordsTheExactBalanceAndTrimmedReference() {
        prepare("entrada", "2.00");
        when(kardex.save(any())).thenAnswer(call -> call.getArgument(0));
        var result = service.register(command("0.15"));
        ArgumentCaptor<StockAlmacen> saved = ArgumentCaptor.forClass(StockAlmacen.class);
        verify(stocks).save(saved.capture());
        assertEquals(new BigDecimal("2.15"), saved.getValue().getCantidad());
        assertEquals(new BigDecimal("2.15"), result.getSaldoCantidad());
        assertEquals(new BigDecimal("0.15"), result.getCantidad());
        assertEquals("DOC-1", result.getDocumentoReferencia());
        assertEquals("compra", result.getOrigenTabla());
        verify(products).findByIdForUpdate(2L);
        verify(user).getCurrentUser();
        assertNull(result.getUsuario());
    }

    @Test void exitCanConsumeTheExactStockWithoutGoingNegative() {
        prepare("salida", "2.00");
        when(kardex.save(any())).thenAnswer(call -> call.getArgument(0));
        assertEquals(new BigDecimal("0.00"), service.register(command("2.00")).getSaldoCantidad());
    }

    private StockMovementCommand command(String amount) {
        return new StockMovementCommand(1L, 2L, " MOV ", new BigDecimal(amount), " DOC-1 ", " compra ", 7L, " ");
    }

    private void prepare(String nature, String amount) {
        Producto product = new Producto(); product.setId(2L); product.setActivo(true);
        Almacen warehouse = new Almacen(); warehouse.setId(1L); warehouse.setActivo(true);
        TipoMovimientoInventario type = new TipoMovimientoInventario(); type.setNaturaleza(nature);
        StockAlmacen stock = new StockAlmacen(); stock.setCantidad(new BigDecimal(amount));
        when(products.findByIdForUpdate(2L)).thenReturn(Optional.of(product));
        when(warehouses.findById(1L)).thenReturn(Optional.of(warehouse));
        when(types.findByCodigoIgnoreCase("MOV")).thenReturn(Optional.of(type));
        when(stocks.findByAlmacenIdAndProductoId(1L, 2L)).thenReturn(Optional.of(stock));
    }
}

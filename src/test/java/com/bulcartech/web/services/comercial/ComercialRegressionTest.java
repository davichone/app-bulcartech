package com.bulcartech.web.services.comercial;

import com.bulcartech.web.dto.comercial.EmisionVentaForm;
import com.bulcartech.web.dto.comercial.RecepcionCompraForm;
import com.bulcartech.web.dto.inventario.StockMovementCommand;
import com.bulcartech.web.entities.comercial.*;
import com.bulcartech.web.entities.general.Almacen;
import com.bulcartech.web.entities.inventario.Producto;
import com.bulcartech.web.repositories.*;
import com.bulcartech.web.security.CurrentUserService;
import com.bulcartech.web.services.finanzas.FinanzasService;
import com.bulcartech.web.services.inventario.*;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Characterization tests for existing financial and inventory interactions. */
class ComercialRegressionTest {
    private final VentaRepository sales = mock(VentaRepository.class);
    private final VentaDetalleRepository saleItems = mock(VentaDetalleRepository.class);
    private final CompraRepository purchases = mock(CompraRepository.class);
    private final CompraDetalleRepository purchaseItems = mock(CompraDetalleRepository.class);
    private final StockMovementService movements = mock(StockMovementService.class);
    private final FinanzasService finance = mock(FinanzasService.class);
    private final VentaService saleService = new VentaService(sales, saleItems, mock(ClienteRepository.class),
            mock(AlmacenRepository.class), mock(EmpleadoRepository.class), mock(ProductoRepository.class),
            mock(CurrentUserService.class), movements, finance, mock(PagosRepository.class),
            mock(StockAlmacenRepository.class), mock(BoletaPdfGenerator.class), mock(FacturaPdfGenerator.class));
    private final CompraService purchaseService = new CompraService(purchases, purchaseItems, mock(ProveedorRepository.class),
            mock(AlmacenRepository.class), mock(EmpleadoRepository.class), mock(ProductoRepository.class),
            movements, mock(CurrentUserService.class), finance);

    @Test void cashSaleIssuesStockBeforeRegisteringPaymentAndConfirms() {
        Venta sale = pendingSale();
        var form = new EmisionVentaForm(); form.setCuentaFinancieraId(9L);
        saleService.issue(1L, form);
        var order = inOrder(movements, finance, sales);
        ArgumentCaptor<StockMovementCommand> command = ArgumentCaptor.forClass(StockMovementCommand.class);
        order.verify(movements).register(command.capture());
        order.verify(finance).registrarVentaContado(sale, 9L);
        order.verify(sales).save(sale);
        assertEquals("VENTA_SALIDA", command.getValue().tipoMovimientoCodigo());
        assertEquals(new BigDecimal("2.50"), command.getValue().cantidad());
        assertEquals("confirmada", sale.getEstado());
    }

    @Test void insufficientStockDoesNotRegisterSalePaymentOrConfirmTheSale() {
        Venta sale = pendingSale();
        when(movements.register(any())).thenThrow(new InventoryBusinessException("Stock insuficiente"));
        var form = new EmisionVentaForm(); form.setCuentaFinancieraId(9L);
        assertThrows(InventoryBusinessException.class, () -> saleService.issue(1L, form));
        verifyNoInteractions(finance);
        verify(sales, never()).save(any());
        assertEquals("pendiente", sale.getEstado());
    }

    @Test void confirmedSalesCannotBeIssuedAgain() {
        Venta sale = pendingSale(); sale.setEstado("confirmada");
        assertThrows(InventoryBusinessException.class, () -> saleService.issue(1L, new EmisionVentaForm()));
        verifyNoInteractions(movements, finance);
    }

    @Test void invoiceWithoutRucCannotMoveStockOrRegisterPayment() {
        Venta sale = pendingSale(); sale.setTipoDocumento("FACTURA");
        var form = new EmisionVentaForm(); form.setCuentaFinancieraId(9L);
        assertThrows(InventoryBusinessException.class, () -> saleService.issue(1L, form));
        verifyNoInteractions(movements, finance);
        verify(sales, never()).save(any());
        assertEquals("pendiente", sale.getEstado());
    }

    @Test void purchaseReceiptRegistersEntryAndPaymentAndMarksReceived() {
        Compra purchase = pendingPurchase();
        var form = new RecepcionCompraForm(); form.setCuentaFinancieraId(9L);
        purchaseService.receive(1L, form);
        verify(finance).registrarPagoContado(purchase, 9L);
        ArgumentCaptor<StockMovementCommand> command = ArgumentCaptor.forClass(StockMovementCommand.class);
        verify(movements).register(command.capture());
        assertEquals("COMPRA_ENTRADA", command.getValue().tipoMovimientoCodigo());
        assertEquals(new BigDecimal("2.50"), command.getValue().cantidad());
        assertEquals("recibida", purchase.getEstado());
        verify(purchases).save(purchase);
    }

    @Test void receivedPurchasesCannotBeReceivedAgain() {
        Compra purchase = pendingPurchase(); purchase.setEstado("recibida");
        assertThrows(InventoryBusinessException.class, () -> purchaseService.receive(1L, new RecepcionCompraForm()));
        verifyNoInteractions(movements, finance);
        verify(purchases, never()).save(any());
    }

    private Venta pendingSale() {
        Venta sale = new Venta(); sale.setId(1L); sale.setEstado("pendiente"); sale.setFormaPago("contado");
        sale.setAlmacen(warehouse()); sale.setCodigo("V-1");
        VentaDetalle item = new VentaDetalle(); item.setProducto(product()); item.setCantidad(new BigDecimal("2.50"));
        when(sales.findByIdForUpdate(1L)).thenReturn(Optional.of(sale));
        when(saleItems.findAllByVentaIdOrderByProductoNombreAsc(1L)).thenReturn(List.of(item));
        return sale;
    }

    private Compra pendingPurchase() {
        Compra purchase = new Compra(); purchase.setId(1L); purchase.setEstado("pendiente"); purchase.setFormaPago("contado");
        purchase.setAlmacenDestino(warehouse()); purchase.setCodigo("C-1");
        CompraDetalle item = new CompraDetalle(); item.setProducto(product()); item.setCantidad(new BigDecimal("2.50"));
        when(purchases.findByIdForUpdate(1L)).thenReturn(Optional.of(purchase));
        when(purchaseItems.findAllByCompraIdOrderByProductoIdAsc(1L)).thenReturn(List.of(item));
        return purchase;
    }

    private Almacen warehouse() { Almacen warehouse = new Almacen(); warehouse.setId(3L); return warehouse; }
    private Producto product() { Producto product = new Producto(); product.setId(4L); return product; }
}

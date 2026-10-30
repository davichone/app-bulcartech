package com.bulcartech.web.services.comercial;

import com.bulcartech.web.dto.comercial.*;
import com.bulcartech.web.entities.terceros.Proveedor;
import com.bulcartech.web.repositories.*;
import com.bulcartech.web.security.CurrentUserService;
import com.bulcartech.web.services.finanzas.FinanzasService;
import com.bulcartech.web.services.inventario.*;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CompraDuplicateTest {
    @Test void supplierIsLockedAndDuplicateIsRejectedBeforeAnyPurchaseOrPaymentWrite() {
        var compras=mock(CompraRepository.class); var proveedores=mock(ProveedorRepository.class);
        var almacenes=mock(AlmacenRepository.class); var movimientos=mock(StockMovementService.class); var finanzas=mock(FinanzasService.class);
        var service=new CompraService(compras,mock(CompraDetalleRepository.class),proveedores,almacenes,
                mock(EmpleadoRepository.class),mock(ProductoRepository.class),movimientos,mock(CurrentUserService.class),finanzas);
        var provider=new Proveedor(); provider.setId(1L);
        when(proveedores.findByIdForUpdate(1L)).thenReturn(Optional.of(provider));
        when(compras.existsDocumento(1L,"FACTURA","F001","123")).thenReturn(true);
        var form=new CompraForm(); form.setProveedorId(1L); form.setTipoDocumento(" factura "); form.setSerieDocumento(" f001 "); form.setNumeroDocumento("123");
        var item=new CompraItemForm(); item.setProductoId(1L); item.setCantidad(BigDecimal.ONE); item.setPrecioFinalUnitario(BigDecimal.ONE); form.setDetalles(List.of(item));
        assertThrows(InventoryBusinessException.class,()->service.create(form));
        var order=inOrder(proveedores,compras); order.verify(proveedores).findByIdForUpdate(1L); order.verify(compras).existsDocumento(1L,"FACTURA","F001","123");
        verify(compras,never()).save(any()); verifyNoInteractions(almacenes,movimientos,finanzas);
    }
}

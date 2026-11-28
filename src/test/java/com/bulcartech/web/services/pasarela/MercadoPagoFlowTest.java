package com.bulcartech.web.services.pasarela;

import com.bulcartech.web.entities.comercial.Pagos;
import com.bulcartech.web.entities.comercial.Venta;
import com.bulcartech.web.repositories.CuentaFinancieraRepository;
import com.bulcartech.web.repositories.PagosRepository;
import com.bulcartech.web.repositories.VentaRepository;
import com.bulcartech.web.services.comercial.VentaService;
import com.bulcartech.web.services.inventario.InventoryBusinessException;
import com.mercadopago.client.payment.PaymentClient;
import com.mercadopago.net.MPResultsResourcesPage;
import com.mercadopago.net.MPSearchRequest;
import com.mercadopago.resources.payment.Payment;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class MercadoPagoFlowTest {
    private static final String REFERENCIA = "venta-de-prueba";
    private final PagosRepository pagos = mock(PagosRepository.class);
    private final VentaRepository ventas = mock(VentaRepository.class);
    private final VentaService ventaService = mock(VentaService.class);
    private final PagosService pagosService = new PagosService(pagos, ventas, mock(CuentaFinancieraRepository.class), ventaService);
    private final Pagos intento = new Pagos();

    @BeforeEach
    void prepararVentaPendiente() {
        var venta = new Venta();
        venta.setId(4L);
        venta.setEstado("pendiente");
        venta.setFormaPago("contado");
        intento.setVenta(venta);
        intento.setMonto(new BigDecimal("50.00"));
        intento.setMoneda("PEN");
        intento.setExternalReference(REFERENCIA);
        intento.setPreferenceId("preferencia");
        intento.setStatusMp("pending");
        when(pagos.findByExternalReferenceForUpdate(REFERENCIA)).thenReturn(Optional.of(intento));
        when(pagos.findFirstByVentaIdOrderByCreatedAtDesc(4L)).thenReturn(Optional.of(intento));
    }

    @Test
    void aplicaUnReintentoAprobadoUnaSolaVez() {
        pagosService.procesarPagoVerificado(pago(101L, "rejected", "50"));
        when(ventaService.confirmarPagoMercadoPago(4L, intento)).thenReturn(true);
        var aprobado = pago(102L, "approved", "50");

        assertTrue(pagosService.procesarPagoVerificado(aprobado));
        assertTrue(pagosService.procesarPagoVerificado(aprobado));
        assertEquals("102", intento.getPaymentId());
        assertThrows(InventoryBusinessException.class,
                () -> pagosService.procesarPagoVerificado(pago(103L, "approved", "50")));
        verify(ventaService, times(1)).confirmarPagoMercadoPago(4L, intento);
    }

    @Test
    void separaImporteIncorrectoDeUnFalloReintentableAlAplicarLaVenta() {
        assertThrows(InventoryBusinessException.class,
                () -> pagosService.procesarPagoVerificado(pago(102L, "approved", "49")));
        verifyNoInteractions(ventaService);

        when(ventaService.confirmarPagoMercadoPago(4L, intento))
                .thenThrow(new InventoryBusinessException("Stock insuficiente"));
        assertThrows(IllegalStateException.class,
                () -> pagosService.procesarPagoVerificado(pago(102L, "approved", "50")));
        assertFalse(intento.isAplicado());
        verify(pagos, never()).save(any());
    }

    @Test
    void verificaUnCobroConLaReferenciaDelEnlaceDeLaVenta() throws Exception {
        var service = new MercadoPagoService(pagosService, ventas);
        ReflectionTestUtils.setField(service, "accessToken", "token-de-prueba");
        when(ventaService.confirmarPagoMercadoPago(4L, intento)).thenReturn(true);
        var pagina = new MPResultsResourcesPage<Payment>();
        pagina.setResults(List.of(pago(101L, "rejected", "50"), pago(102L, "approved", "50")));
        try (var clientes = mockConstruction(PaymentClient.class, (client, context) ->
                when(client.search(any(MPSearchRequest.class))).thenReturn(pagina))) {
            assertTrue(service.verificarPagoDeVenta(4L));
            verify(clientes.constructed().getFirst()).search(argThat(filtro ->
                    REFERENCIA.equals(filtro.getFilters().get("external_reference"))));
        }
        assertEquals("102", intento.getPaymentId());
        verify(ventaService).confirmarPagoMercadoPago(4L, intento);
    }

    private Payment pago(long id, String estado, String monto) {
        var pago = mock(Payment.class);
        when(pago.getId()).thenReturn(id);
        when(pago.getExternalReference()).thenReturn(REFERENCIA);
        when(pago.getStatus()).thenReturn(estado);
        when(pago.getCurrencyId()).thenReturn("PEN");
        when(pago.getTransactionAmount()).thenReturn(new BigDecimal(monto));
        return pago;
    }
}

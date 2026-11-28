package com.bulcartech.web.services.pasarela;

import com.bulcartech.web.entities.comercial.Pagos;
import com.bulcartech.web.entities.comercial.Venta;
import com.bulcartech.web.entities.finanzas.CuentaFinanciera;
import com.bulcartech.web.repositories.CuentaFinancieraRepository;
import com.bulcartech.web.repositories.PagosRepository;
import com.bulcartech.web.repositories.VentaRepository;
import com.bulcartech.web.services.comercial.VentaService;
import com.bulcartech.web.services.inventario.InventoryBusinessException;
import com.mercadopago.resources.payment.Payment;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PagosService {

    public record Intento(Long id, String externalReference, String initPoint, boolean reutilizado) { }

    private static final List<String> INTENTOS_REUTILIZABLES = List.of("creando", "pending", "in_process", "rejected", "cancelled", "approved");
    private static final List<String> PAGOS_REINTENTABLES = List.of("rejected", "cancelled");

    private final PagosRepository pagos;
    private final VentaRepository ventas;
    private final CuentaFinancieraRepository cuentas;
    private final VentaService ventaService;

    @Transactional(readOnly = true)
    public Page<Pagos> buscarHistorial(String estado, String texto, LocalDateTime desde,
                                       LocalDateTime hastaExclusivo, Pageable pageable) {
        String estadoFiltro = estado == null || estado.isBlank() ? null : estado.trim().toLowerCase();
        String textoFiltro = texto == null ? "" : texto.trim().toLowerCase(Locale.ROOT);
        return pagos.buscarHistorial(estadoFiltro, textoFiltro, desde, hastaExclusivo, pageable);
    }


    @Transactional
    public Intento crearIntento(Long ventaId, Long cuentaId) {
        Venta venta = ventas.findByIdForUpdate(ventaId)
                .orElseThrow(() -> new InventoryBusinessException("Venta inexistente"));
        if (!"pendiente".equals(venta.getEstado()))
            throw new InventoryBusinessException("Solo se puede generar un link para ventas pendientes");
        if (!"contado".equals(venta.getFormaPago()))
            throw new InventoryBusinessException("Mercado Pago requiere que la venta sea al contado");
        if (venta.getTotal() == null || venta.getTotal().signum() <= 0)
            throw new InventoryBusinessException("El total de la venta debe ser mayor que cero");

        var previo = pagos.findFirstByVentaIdAndStatusMpInOrderByCreatedAtDesc(ventaId, INTENTOS_REUTILIZABLES);
        if (previo.isPresent()) {
            Pagos existente = previo.get();
            boolean creacionCaducada = "creando".equals(existente.getStatusMp())
                    && existente.getCreatedAt().isBefore(LocalDateTime.now().minusMinutes(5));
            if (creacionCaducada) {
                existente.setStatusMp("error");
                pagos.save(existente);
            } else {
                if ("approved".equals(existente.getStatusMp()))
                    throw new InventoryBusinessException("El pago ya fue aprobado y está pendiente de aplicar a la venta");
                if (!existente.getCuentaFinanciera().getId().equals(cuentaId))
                    throw new InventoryBusinessException("Ya existe un intento activo asociado a otra cuenta de destino");
                if (existente.getInitPoint() != null)
                    return new Intento(existente.getId(), existente.getExternalReference(), existente.getInitPoint(), true);
                throw new InventoryBusinessException("Ya se está creando un link para esta venta; inténtelo nuevamente en unos segundos");
            }
        }

        CuentaFinanciera cuenta = cuentas.findByIdForUpdate(cuentaId)
                .orElseThrow(() -> new InventoryBusinessException("Seleccione una cuenta financiera válida"));
        if (!Boolean.TRUE.equals(cuenta.getActivo()) || !"PEN".equalsIgnoreCase(cuenta.getMoneda()))
            throw new InventoryBusinessException("Seleccione una cuenta activa en soles");

        Pagos pago = new Pagos();
        pago.setVenta(venta);
        pago.setCuentaFinanciera(cuenta);
        pago.setExternalReference("v" + venta.getId() + "-" + UUID.randomUUID());
        pago.setMonto(venta.getTotal());
        pago.setMoneda("PEN");
        pago.setStatusMp("creando");
        pagos.saveAndFlush(pago);
        return new Intento(pago.getId(), pago.getExternalReference(), null, false);
    }

    @Transactional
    public void guardarPreferencia(Long intentoId, String preferenceId, String initPoint) {
        Pagos pago = pagos.findById(intentoId)
                .orElseThrow(() -> new InventoryBusinessException("Intento de pago inexistente"));
        pago.setPreferenceId(preferenceId);
        pago.setInitPoint(initPoint);
        if ("creando".equals(pago.getStatusMp())) pago.setStatusMp("pending");
        pagos.save(pago);
    }

    @Transactional
    public void marcarErrorDeCreacion(Long intentoId) {
        pagos.findById(intentoId).ifPresent(pago -> {
            if ("creando".equals(pago.getStatusMp()) && pago.getPaymentId() == null) {
                pago.setStatusMp("error");
                pagos.save(pago);
            }
        });
    }

    @Transactional
    public boolean procesarPagoVerificado(Payment payment) {
        if (payment == null || payment.getId() == null || payment.getExternalReference() == null)
            throw new InventoryBusinessException("La notificación no contiene una referencia de pago válida");

        Pagos pago = pagos.findByExternalReferenceForUpdate(payment.getExternalReference())
                .orElseThrow(() -> new InventoryBusinessException("El pago no corresponde a un intento registrado"));
        if (payment.getTransactionAmount() == null
                || payment.getTransactionAmount().compareTo(pago.getMonto()) != 0
                || !pago.getMoneda().equalsIgnoreCase(payment.getCurrencyId()))
            throw new InventoryBusinessException("El importe o la moneda del pago no coincide con la venta");

        String paymentId = payment.getId().toString();
        if (pago.getPaymentId() != null && !pago.getPaymentId().equals(paymentId)) {
            boolean reintento = !pago.isAplicado() && PAGOS_REINTENTABLES.contains(pago.getStatusMp());
            if (!reintento)
                throw new InventoryBusinessException("El intento ya está asociado a otro pago de Mercado Pago");
        }

        pago.setPaymentId(paymentId);
        pago.setStatusMp(payment.getStatus() == null ? "unknown" : payment.getStatus());
        pago.setMedioDePago(payment.getPaymentMethodId());

        if ("approved".equalsIgnoreCase(payment.getStatus()) && !pago.isAplicado()
                && "pendiente".equals(pago.getVenta().getEstado())) {
            try {
                pago.setAplicado(ventaService.confirmarPagoMercadoPago(pago.getVenta().getId(), pago));
            } catch (InventoryBusinessException ex) {
                throw new IllegalStateException("No se pudo aplicar el pago aprobado a la venta", ex);
            }
        }
        pagos.save(pago);
        return pago.isAplicado();
    }

    @Transactional(readOnly = true)
    public String referenciaDelUltimoCheckout(Long ventaId) {
        return pagos.findFirstByVentaIdOrderByCreatedAtDesc(ventaId)
                .filter(pago -> pago.getPreferenceId() != null)
                .map(Pagos::getExternalReference)
                .orElseThrow(() -> new InventoryBusinessException("La venta no tiene un enlace de Mercado Pago para verificar"));
    }
}

package com.bulcartech.web.services.comercial;

import com.bulcartech.web.dto.comercial.*;
import com.bulcartech.web.dto.inventario.StockMovementCommand;
import com.bulcartech.web.entities.comercial.*;
import com.bulcartech.web.entities.finanzas.*;
import com.bulcartech.web.repositories.*;
import com.bulcartech.web.security.CurrentUserService;
import com.bulcartech.web.services.finanzas.FinanzasService;
import com.bulcartech.web.services.inventario.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DevolucionVentaService {
    public record Linea(VentaDetalle detalle, BigDecimal devuelto, BigDecimal disponible) {
    }

    public record Data(Page<DevolucionVenta> devoluciones, Map<Long, List<DevolucionVentaDetalle>> detalles) {
    }

    private final DevolucionVentaRepository devoluciones;
    private final DevolucionVentaDetalleRepository detallesDev;
    private final VentaRepository ventas;
    private final VentaDetalleRepository detallesVenta;
    private final CuentaPorCobrarRepository cuentasCobrar;
    private final CuentaFinancieraRepository cuentas;
    private final StockMovementService stock;
    private final FinanzasService finanzas;
    private final CurrentUserService usuario;


    @Transactional(readOnly = true)
    public Data list(int page) {
        Page<DevolucionVenta> p = devoluciones.findAll(PageRequest.of(Math.max(0, page), 20, Sort.by(Sort.Order.desc("fecha"), Sort.Order.desc("id"))));
        List<Long> ids = p.getContent().stream().map(DevolucionVenta::getId).toList();
        Map<Long, List<DevolucionVentaDetalle>> map = ids.isEmpty() ? Map.of() : detallesDev.findAllByDevolucionVentaIdIn(ids).stream().collect(Collectors.groupingBy(x -> x.getDevolucionVenta().getId()));
        return new Data(p, map);
    }

    @Transactional(readOnly = true)
    public Venta venta(Long id) {
        Venta v = ventas.findWithRelationsById(id).orElseThrow(() -> new InventoryBusinessException("Venta inexistente"));
        if (!"confirmada".equals(v.getEstado()))
            throw new InventoryBusinessException("Solo se devuelven ventas confirmadas");
        return v;
    }

    @Transactional(readOnly = true)
    public List<Linea> lineas(Long ventaId) {
        venta(ventaId);
        return detallesVenta.findAllByVentaIdOrderByProductoNombreAsc(ventaId).stream().map(d -> {
            BigDecimal dev = detallesDev.cantidadDevuelta(d.getId());
            return new Linea(d, dev, d.getCantidad().subtract(dev));
        }).filter(x -> x.disponible().signum() > 0).toList();
    }

    @Transactional
    public void create(DevolucionVentaForm form) {
        if (form.getVentaId() == null) throw new InventoryBusinessException("Seleccione la venta");
        Venta venta = ventas.findByIdForUpdate(form.getVentaId()).orElseThrow(() -> new InventoryBusinessException("Venta inexistente"));
        if (!"confirmada".equals(venta.getEstado()))
            throw new InventoryBusinessException("Solo se devuelven ventas confirmadas");
        if (form.getMotivo() == null || form.getMotivo().isBlank())
            throw new InventoryBusinessException("Indique el motivo");
        if (form.getFecha() == null || form.getFecha().isBefore(venta.getFecha()))
            throw new InventoryBusinessException("La fecha no puede ser anterior a la venta");
        Map<Long, VentaDetalle> originals = detallesVenta.findAllByVentaIdOrderByProductoNombreAsc(venta.getId()).stream().collect(Collectors.toMap(VentaDetalle::getId, x -> x));
        List<DevolucionVentaItemForm> selected = form.getDetalles() == null ? List.of() : form.getDetalles().stream().filter(x -> x.getCantidad() != null && x.getCantidad().signum() > 0).toList();
        if (selected.isEmpty()) throw new InventoryBusinessException("Ingrese al menos una cantidad a devolver");
        Set<Long> unique = new HashSet<>();
        BigDecimal total = BigDecimal.ZERO;
        for (var item : selected) {
            if (item.getVentaDetalleId() == null || !unique.add(item.getVentaDetalleId()))
                throw new InventoryBusinessException("Detalle inválido o repetido");
            VentaDetalle original = originals.get(item.getVentaDetalleId());
            if (original == null || original.getProducto() == null)
                throw new InventoryBusinessException("El detalle no pertenece a la venta");
            BigDecimal available = original.getCantidad().subtract(detallesDev.cantidadDevuelta(original.getId()));
            if (item.getCantidad().compareTo(available) > 0)
                throw new InventoryBusinessException("La devolución de " + original.getProducto().getNombre() + " supera " + available);
            total = total.add(item.getCantidad().multiply(original.getPrecioFinalUnitario()).setScale(2, RoundingMode.HALF_UP));
        }
        if (total.signum() <= 0) throw new InventoryBusinessException("El monto de devolución debe ser mayor que cero");
        BigDecimal applied = BigDecimal.ZERO, refund = total;
        CuentaPorCobrar cxc = null;
        if ("credito".equals(venta.getFormaPago())) {
            cxc = cuentasCobrar.findByVentaIdForUpdate(venta.getId()).orElseThrow(() -> new InventoryBusinessException("La venta a crédito no tiene cuenta por cobrar"));
            if (total.compareTo(cxc.getMontoTotal()) > 0)
                throw new InventoryBusinessException("El monto supera la cuenta por cobrar restante");
            BigDecimal pending = cxc.getMontoTotal().subtract(cxc.getMontoPagado()).max(BigDecimal.ZERO);
            applied = total.min(pending);
            refund = total.subtract(applied);
        }
        if (refund.signum() > 0 && form.getCuentaFinancieraId() == null)
            throw new InventoryBusinessException("Seleccione la cuenta desde donde se realizará el reembolso");
        DevolucionVenta dev = new DevolucionVenta();
        dev.setCodigo("DEV-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + UUID.randomUUID().toString().substring(0, 4));
        dev.setVenta(venta);
        dev.setAlmacen(venta.getAlmacen());
        dev.setFecha(form.getFecha());
        dev.setMotivo(form.getMotivo().trim());
        dev.setMontoTotal(total);
        dev.setMontoAplicadoCxc(applied);
        dev.setMontoReembolsado(refund);
        dev.setEstado("registrada");
        dev.setObservaciones(clean(form.getObservaciones()));
        dev.setUsuario(usuario.requireCurrentUser());
        if (refund.signum() > 0)
            dev.setCuentaFinanciera(cuentas.findById(form.getCuentaFinancieraId()).orElseThrow(() -> new InventoryBusinessException("Cuenta inexistente")));
        dev = devoluciones.save(dev);
        for (var item : selected) {
            VentaDetalle original = originals.get(item.getVentaDetalleId());
            DevolucionVentaDetalle detail = new DevolucionVentaDetalle();
            detail.setDevolucionVenta(dev);
            detail.setVentaDetalle(original);
            detail.setProducto(original.getProducto());
            detail.setCantidad(item.getCantidad());
            detail.setPrecioFinalUnitario(original.getPrecioFinalUnitario());
            detail.setImporteTotalLinea(item.getCantidad().multiply(original.getPrecioFinalUnitario()).setScale(2, RoundingMode.HALF_UP));
            detallesDev.save(detail);
            stock.register(new StockMovementCommand(venta.getAlmacen().getId(), original.getProducto().getId(), "DEVOLUCION_VENTA_ENTRADA", item.getCantidad(), dev.getCodigo(), "comercial.devoluciones_venta", dev.getId(), dev.getMotivo()));
        }
        if (cxc != null) {
            cxc.setMontoTotal(cxc.getMontoTotal().subtract(total));
            cxc.setMontoPagado(cxc.getMontoPagado().subtract(refund));
            if (cxc.getMontoPagado().signum() < 0) cxc.setMontoPagado(BigDecimal.ZERO);
            cxc.setEstado(cxc.getMontoTotal().signum() == 0 || cxc.getMontoPagado().compareTo(cxc.getMontoTotal()) >= 0 ? "pagado" : cxc.getMontoPagado().signum() > 0 ? "parcial" : "pendiente");
            cuentasCobrar.save(cxc);
        }
        finanzas.registrarReembolsoVenta(dev, form.getCuentaFinancieraId(), refund);
    }

    @Transactional
    public void cancelConfirmed(Long ventaId, AnulacionConfirmadaForm anulacion) {
        Venta venta = ventas.findByIdForUpdate(ventaId).orElseThrow(() -> new InventoryBusinessException("Venta inexistente"));
        if (!"confirmada".equals(venta.getEstado()))
            throw new InventoryBusinessException("Solo se anulan ventas confirmadas");
        List<Linea> disponibles = lineas(ventaId);
        List<VentaDetalle> originales = detallesVenta.findAllByVentaIdOrderByProductoNombreAsc(ventaId);
        if (disponibles.size() != originales.size() || disponibles.stream().anyMatch(x -> x.devuelto().signum() > 0))
            throw new InventoryBusinessException("La venta tiene devoluciones previas; complete la devolución manualmente");
        DevolucionVentaForm form = new DevolucionVentaForm();
        form.setVentaId(ventaId);
        form.setFecha(anulacion.getFecha());
        form.setMotivo(anulacion.getMotivo());
        form.setCuentaFinancieraId(anulacion.getCuentaFinancieraId());
        form.setObservaciones("Anulación total de la venta " + venta.getCodigo());
        form.setDetalles(disponibles.stream().map(x -> {
            DevolucionVentaItemForm i = new DevolucionVentaItemForm();
            i.setVentaDetalleId(x.detalle().getId());
            i.setCantidad(x.disponible());
            return i;
        }).toList());
        create(form);
        venta.setEstado("anulada");
        ventas.save(venta);
    }

    private String clean(String v) {
        return v == null || v.isBlank() ? null : v.trim();
    }
}

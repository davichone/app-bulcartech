package com.bulcartech.web.services.comercial;

import com.bulcartech.web.dto.comercial.*;
import com.bulcartech.web.dto.inventario.StockMovementCommand;
import com.bulcartech.web.entities.comercial.*;
import com.bulcartech.web.entities.finanzas.CuentaPorPagar;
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
public class DevolucionCompraService {
    public record Linea(CompraDetalle detalle, BigDecimal devuelto, BigDecimal disponible) {
    }

    public record Data(Page<DevolucionCompra> devoluciones, Map<Long, List<DevolucionCompraDetalle>> detalles) {
    }

    private final DevolucionCompraRepository devoluciones;
    private final DevolucionCompraDetalleRepository detallesDev;
    private final CompraRepository compras;
    private final CompraDetalleRepository detallesCompra;
    private final CuentaPorPagarRepository cuentasPagar;
    private final CuentaFinancieraRepository cuentas;
    private final StockMovementService stock;
    private final FinanzasService finanzas;
    private final CurrentUserService usuario;


    @Transactional(readOnly = true)
    public Data list(int page) {
        Page<DevolucionCompra> p = devoluciones.findAll(PageRequest.of(Math.max(0, page), 20, Sort.by(Sort.Order.desc("fecha"), Sort.Order.desc("id"))));
        List<Long> ids = p.getContent().stream().map(DevolucionCompra::getId).toList();
        Map<Long, List<DevolucionCompraDetalle>> map = ids.isEmpty() ? Map.of() : detallesDev.findAllByDevolucionCompraIdIn(ids).stream().collect(Collectors.groupingBy(x -> x.getDevolucionCompra().getId()));
        return new Data(p, map);
    }

    @Transactional(readOnly = true)
    public Compra compra(Long id) {
        Compra c = compras.findById(id).orElseThrow(() -> new InventoryBusinessException("Compra inexistente"));
        if (!"recibida".equals(c.getEstado()))
            throw new InventoryBusinessException("Solo se devuelven compras recibidas");
        return c;
    }

    @Transactional(readOnly = true)
    public List<Linea> lineas(Long compraId) {
        compra(compraId);
        return detallesCompra.findAllByCompraIdOrderByProductoIdAsc(compraId).stream().map(d -> {
            BigDecimal dev = detallesDev.cantidadDevuelta(d.getId());
            return new Linea(d, dev, d.getCantidad().subtract(dev));
        }).filter(x -> x.disponible().signum() > 0).toList();
    }

    @Transactional
    public void create(DevolucionCompraForm form) {
        if (form.getCompraId() == null) throw new InventoryBusinessException("Seleccione la compra");
        Compra compra = compras.findByIdForUpdate(form.getCompraId()).orElseThrow(() -> new InventoryBusinessException("Compra inexistente"));
        if (!"recibida".equals(compra.getEstado()))
            throw new InventoryBusinessException("Solo se devuelven compras recibidas");
        if (form.getMotivo() == null || form.getMotivo().isBlank())
            throw new InventoryBusinessException("Indique el motivo");
        if (form.getFecha() == null || form.getFecha().isBefore(compra.getFecha()))
            throw new InventoryBusinessException("La fecha no puede ser anterior a la compra");
        Map<Long, CompraDetalle> originals = detallesCompra.findAllByCompraIdOrderByProductoIdAsc(compra.getId()).stream().collect(Collectors.toMap(CompraDetalle::getId, x -> x));
        List<DevolucionCompraItemForm> selected = form.getDetalles() == null ? List.of() : form.getDetalles().stream().filter(x -> x.getCantidad() != null && x.getCantidad().signum() > 0).toList();
        if (selected.isEmpty()) throw new InventoryBusinessException("Ingrese al menos una cantidad a devolver");
        Set<Long> unique = new HashSet<>();
        BigDecimal total = BigDecimal.ZERO;
        for (var item : selected) {
            if (item.getCompraDetalleId() == null || !unique.add(item.getCompraDetalleId()))
                throw new InventoryBusinessException("Detalle inválido o repetido");
            CompraDetalle original = originals.get(item.getCompraDetalleId());
            if (original == null) throw new InventoryBusinessException("El detalle no pertenece a la compra");
            BigDecimal disponible = original.getCantidad().subtract(detallesDev.cantidadDevuelta(original.getId()));
            if (item.getCantidad().compareTo(disponible) > 0)
                throw new InventoryBusinessException("La devolución de " + original.getProducto().getNombre() + " supera " + disponible);
            total = total.add(item.getCantidad().multiply(original.getPrecioFinalUnitario()).setScale(2, RoundingMode.HALF_UP));
        }
        if (total.signum() <= 0) throw new InventoryBusinessException("El monto de devolución debe ser mayor que cero");
        BigDecimal aplicado = BigDecimal.ZERO, reintegro = total;
        CuentaPorPagar cxp = null;
        if ("credito".equals(compra.getFormaPago())) {
            cxp = cuentasPagar.findByCompraIdForUpdate(compra.getId()).orElseThrow(() -> new InventoryBusinessException("La compra a crédito no tiene cuenta por pagar"));
            if (total.compareTo(cxp.getMontoTotal()) > 0)
                throw new InventoryBusinessException("El monto supera la cuenta por pagar restante");
            BigDecimal pendiente = cxp.getMontoTotal().subtract(cxp.getMontoPagado()).max(BigDecimal.ZERO);
            aplicado = total.min(pendiente);
            reintegro = total.subtract(aplicado);
        }
        if (reintegro.signum() > 0 && form.getCuentaFinancieraId() == null)
            throw new InventoryBusinessException("Seleccione la cuenta donde ingresará el reintegro");
        DevolucionCompra dev = new DevolucionCompra();
        dev.setCodigo("DCM-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + UUID.randomUUID().toString().substring(0, 4));
        dev.setCompra(compra);
        dev.setAlmacen(compra.getAlmacenDestino());
        dev.setFecha(form.getFecha());
        dev.setMotivo(form.getMotivo().trim());
        dev.setMontoTotal(total);
        dev.setMontoAplicadoCxp(aplicado);
        dev.setMontoReintegrado(reintegro);
        dev.setEstado("registrada");
        dev.setObservaciones(clean(form.getObservaciones()));
        dev.setUsuario(usuario.requireCurrentUser());
        if (reintegro.signum() > 0)
            dev.setCuentaFinanciera(cuentas.findById(form.getCuentaFinancieraId()).orElseThrow(() -> new InventoryBusinessException("Cuenta inexistente")));
        dev = devoluciones.save(dev);
        for (var item : selected) {
            CompraDetalle original = originals.get(item.getCompraDetalleId());
            DevolucionCompraDetalle detail = new DevolucionCompraDetalle();
            detail.setDevolucionCompra(dev);
            detail.setCompraDetalle(original);
            detail.setProducto(original.getProducto());
            detail.setCantidad(item.getCantidad());
            detail.setPrecioFinalUnitario(original.getPrecioFinalUnitario());
            detail.setImporteTotalLinea(item.getCantidad().multiply(original.getPrecioFinalUnitario()).setScale(2, RoundingMode.HALF_UP));
            detallesDev.save(detail);
            stock.register(new StockMovementCommand(compra.getAlmacenDestino().getId(), original.getProducto().getId(), "DEVOLUCION_COMPRA_SALIDA", item.getCantidad(), dev.getCodigo(), "comercial.devoluciones_compra", dev.getId(), dev.getMotivo()));
        }
        if (cxp != null) {
            cxp.setMontoTotal(cxp.getMontoTotal().subtract(total));
            cxp.setMontoPagado(cxp.getMontoPagado().subtract(reintegro).max(BigDecimal.ZERO));
            cxp.setEstado(cxp.getMontoTotal().signum() == 0 || cxp.getMontoPagado().compareTo(cxp.getMontoTotal()) >= 0 ? "pagado" : cxp.getMontoPagado().signum() > 0 ? "parcial" : "pendiente");
            cuentasPagar.save(cxp);
        }
        finanzas.registrarReintegroCompra(dev, form.getCuentaFinancieraId(), reintegro);
    }

    @Transactional
    public void cancelReceived(Long compraId, AnulacionConfirmadaForm anulacion) {
        Compra compra = compras.findByIdForUpdate(compraId).orElseThrow(() -> new InventoryBusinessException("Compra inexistente"));
        if (!"recibida".equals(compra.getEstado()))
            throw new InventoryBusinessException("Solo se anulan compras recibidas");
        List<Linea> disponibles = lineas(compraId);
        List<CompraDetalle> originales = detallesCompra.findAllByCompraIdOrderByProductoIdAsc(compraId);
        if (disponibles.size() != originales.size() || disponibles.stream().anyMatch(x -> x.devuelto().signum() > 0))
            throw new InventoryBusinessException("La compra tiene devoluciones previas; complete la devolución manualmente");
        DevolucionCompraForm form = new DevolucionCompraForm();
        form.setCompraId(compraId);
        form.setFecha(anulacion.getFecha());
        form.setMotivo(anulacion.getMotivo());
        form.setCuentaFinancieraId(anulacion.getCuentaFinancieraId());
        form.setObservaciones("Anulación total de la compra " + compra.getCodigo());
        form.setDetalles(disponibles.stream().map(x -> {
            DevolucionCompraItemForm i = new DevolucionCompraItemForm();
            i.setCompraDetalleId(x.detalle().getId());
            i.setCantidad(x.disponible());
            return i;
        }).toList());
        create(form);
        compra.setEstado("anulada");
        compras.save(compra);
    }

    private String clean(String v) {
        return v == null || v.isBlank() ? null : v.trim();
    }
}

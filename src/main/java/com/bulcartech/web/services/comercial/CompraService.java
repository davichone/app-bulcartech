package com.bulcartech.web.services.comercial;

import com.bulcartech.web.dto.comercial.*;
import com.bulcartech.web.dto.inventario.StockMovementCommand;
import com.bulcartech.web.entities.comercial.*;
import com.bulcartech.web.entities.general.Almacen;
import com.bulcartech.web.entities.inventario.Producto;
import com.bulcartech.web.entities.terceros.*;
import com.bulcartech.web.repositories.*;
import com.bulcartech.web.security.CurrentUserService;
import com.bulcartech.web.services.finanzas.FinanzasService;
import com.bulcartech.web.services.inventario.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.*;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CompraService {
    public record Data(Page<Compra> compras, Map<Long, List<CompraDetalle>> detalles) {
    }

    private final CompraRepository compras;
    private final CompraDetalleRepository detalles;
    private final ProveedorRepository proveedores;
    private final AlmacenRepository almacenes;
    private final EmpleadoRepository empleados;
    private final ProductoRepository productos;
    private final StockMovementService movimientos;
    private final CurrentUserService usuario;
    private final FinanzasService finanzas;

    @Transactional(readOnly = true)
    public Data list(int page, Long almacenId, String tipoProducto, java.time.LocalDate desde, java.time.LocalDate hasta) {
        String tipo = clean(tipoProducto);
        if (tipo != null && !Set.of("materia_prima", "producto_terminado", "agregado", "insumo", "repuesto").contains(tipo))
            tipo = null;
        Page<Compra> cs = compras.buscar(almacenId, tipo, desde, hasta, PageRequest.of(Math.max(0, page), 30, Sort.by(Sort.Order.desc("fecha"), Sort.Order.desc("id"))));
        List<Long> ids = cs.getContent().stream().map(Compra::getId).toList();
        Map<Long, List<CompraDetalle>> dm = ids.isEmpty() ? Map.of() : detalles.findAllByCompraIdIn(ids).stream().collect(Collectors.groupingBy(x -> x.getCompra().getId()));
        return new Data(cs, dm);
    }

    @Transactional(readOnly = true)
    public Data list(int page) {
        return list(page, null, null, null, null);
    }

    public List<Proveedor> proveedores() {
        return proveedores.search("");
    }

    public List<Almacen> almacenes() {
        return almacenes.findAllByActivoTrueOrderByNombreAsc();
    }

    public List<Empleado> compradores() {
        return empleados.findAllByActivoTrueOrderByPersonaNombreMostradoAsc();
    }

    public List<Producto> productos() {
        return productos.findAllByActivoTrueOrderByNombreAsc();
    }

    @Transactional
    public void create(CompraForm f) {
        validate(f);
        // Serialize document checks for the same supplier, including concurrent submissions.
        Proveedor prov = proveedores.findByIdForUpdate(f.getProveedorId()).orElseThrow(() -> new InventoryBusinessException("Proveedor inexistente"));
        String numero = clean(f.getNumeroDocumento());
        if (numero != null && compras.existsDocumento(prov.getId(), documentPart(f.getTipoDocumento()), documentPart(f.getSerieDocumento()), numero))
            throw new InventoryBusinessException("El comprobante ya está registrado para este proveedor");
        Almacen alm = almacenes.findById(f.getAlmacenId()).orElseThrow(() -> new InventoryBusinessException("Almacén inexistente"));
        Empleado emp = empleados.findById(f.getCompradorId()).orElseThrow(() -> new InventoryBusinessException("Comprador inexistente"));
        BigDecimal total = f.getDetalles().stream().map(i -> i.getCantidad().multiply(i.getPrecioFinalUnitario()).setScale(2, RoundingMode.HALF_UP)).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal neto = total.divide(new BigDecimal("1.18"), 2, RoundingMode.HALF_UP);
        Compra c = new Compra();
        c.setCodigo("CMP-" + java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + UUID.randomUUID().toString().substring(0, 4));
        c.setProveedor(prov);
        c.setAlmacenDestino(alm);
        c.setComprador(emp);
        c.setFecha(f.getFecha());
        c.setTipoDocumento(clean(f.getTipoDocumento()));
        c.setSerieDocumento(clean(f.getSerieDocumento()));
        c.setNumeroDocumento(clean(f.getNumeroDocumento()));
        c.setFormaPago(f.getFormaPago());
        c.setBaseSinIgv(neto);
        c.setIgv(total.subtract(neto));
        c.setTotal(total);
        c.setEstado("pendiente");
        c.setUsuario(usuario.requireCurrentUser());
        c.setObservaciones(clean(f.getObservaciones()));
        c = compras.save(c);
        for (CompraItemForm i : f.getDetalles()) {
            Producto p = productos.findById(i.getProductoId()).orElseThrow(() -> new InventoryBusinessException("Producto inexistente"));
            com.bulcartech.web.services.inventario.InventoryQuantityRules.validate(p, i.getCantidad());
            CompraDetalle d = new CompraDetalle();
            d.setCompra(c);
            d.setProducto(p);
            d.setCantidad(i.getCantidad());
            d.setPrecioFinalUnitario(i.getPrecioFinalUnitario());
            d.setImporteTotalLinea(i.getCantidad().multiply(i.getPrecioFinalUnitario()).setScale(2, RoundingMode.HALF_UP));
            detalles.save(d);
        }
    }

    @Transactional
    public void receive(Long id, RecepcionCompraForm f) {
        Compra c = locked(id);
        pending(c, "recibir");
        if ("contado".equals(c.getFormaPago())) finanzas.registrarPagoContado(c, f.getCuentaFinancieraId());
        else finanzas.crearCuentaPorPagar(c, f.getFechaVencimiento());
        for (CompraDetalle d : detalles.findAllByCompraIdOrderByProductoIdAsc(id))
            movimientos.register(new StockMovementCommand(c.getAlmacenDestino().getId(), d.getProducto().getId(), "COMPRA_ENTRADA", d.getCantidad(), c.getCodigo(), "comercial.compras", c.getId(), c.getObservaciones()));
        c.setEstado("recibida");
        compras.save(c);
    }

    @Transactional
    public void cancel(Long id) {
        Compra c = locked(id);
        pending(c, "anular");
        c.setEstado("anulada");
        compras.save(c);
    }

    private Compra locked(Long id) {
        return compras.findByIdForUpdate(id).orElseThrow(() -> new InventoryBusinessException("Compra inexistente"));
    }

    private void pending(Compra c, String a) {
        if (!"pendiente".equals(c.getEstado()))
            throw new InventoryBusinessException("Solo puede " + a + " compras pendientes");
    }

    private void validate(CompraForm f) {
        if (f == null || f.getDetalles() == null || f.getDetalles().isEmpty())
            throw new InventoryBusinessException("Agregue al menos un producto");
        CommercialDocumentRules.reference(f.getTipoDocumento(), f.getSerieDocumento(), f.getNumeroDocumento());
        if (!"contado".equals(f.getFormaPago()) && !"credito".equals(f.getFormaPago()))
            throw new InventoryBusinessException("Forma de pago inválida");
        Set<Long> s = new HashSet<>();
        for (CompraItemForm i : f.getDetalles()) {
            if (i == null || i.getProductoId() == null || i.getCantidad() == null || i.getPrecioFinalUnitario() == null || i.getCantidad().signum() <= 0 || i.getPrecioFinalUnitario().signum() <= 0)
                throw new InventoryBusinessException("Complete los productos");
            if (!s.add(i.getProductoId())) throw new InventoryBusinessException("No repita productos");
        }
    }

    private String clean(String v) {
        return v == null || v.isBlank() ? null : v.trim();
    }

    private String documentPart(String value) { String result = clean(value); return result == null ? "" : result.toUpperCase(Locale.ROOT); }
}

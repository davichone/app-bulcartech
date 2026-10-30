package com.bulcartech.web.services.comercial;

import com.bulcartech.web.dto.comercial.*;
import com.bulcartech.web.dto.inventario.StockMovementCommand;
import com.bulcartech.web.entities.comercial.*;
import com.bulcartech.web.entities.general.Almacen;
import com.bulcartech.web.entities.general.Empresa;
import com.bulcartech.web.entities.inventario.Producto;
import com.bulcartech.web.entities.terceros.*;
import com.bulcartech.web.repositories.*;
import com.bulcartech.web.security.CurrentUserService;
import com.bulcartech.web.services.finanzas.FinanzasService;
import com.bulcartech.web.services.inventario.InventoryBusinessException;
import com.bulcartech.web.services.inventario.StockMovementService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import java.io.IOException;

@Service
@RequiredArgsConstructor
public class VentaService {
    private static final List<String> INTENTOS_PAGO_ACTIVOS = List.of("creando", "pending", "in_process");
    public record Data(Page<Venta> ventas, Map<Long, List<VentaDetalle>> detalles,
                       Map<Long, Pagos> pagos, Set<Long> ventasConIntentoPago) {
    }

    private final VentaRepository ventas;
    private final VentaDetalleRepository detalles;
    private final ClienteRepository clientes;
    private final AlmacenRepository almacenes;
    private final EmpleadoRepository empleados;
    private final ProductoRepository productos;
    private final CurrentUserService currentUser;
    private final StockMovementService stockMovements;
    private final FinanzasService finanzas;
    private final PagosRepository pagos;
    private final StockAlmacenRepository stock;
    private final BoletaPdfGenerator boletaPdfGenerator;
    private final FacturaPdfGenerator facturaPdfGenerator;


    @Transactional(readOnly = true)
    public Data list(int page, Long almacenId, String tipoVenta, java.time.LocalDate desde, java.time.LocalDate hasta) {
        String tipo = clean(tipoVenta);
        if (tipo != null && !Set.of("bloques", "agregados", "mixto").contains(tipo)) tipo = null;
        Page<Venta> result = ventas.buscar(almacenId, tipo, desde, hasta, PageRequest.of(Math.max(0, page), 30,
                Sort.by(Sort.Order.desc("fecha"), Sort.Order.desc("id"))));
        List<Long> ids = result.getContent().stream().map(Venta::getId).toList();
        Map<Long, List<VentaDetalle>> grouped = ids.isEmpty() ? Map.of() :
                detalles.findAllByVentaIdIn(ids).stream()
                        .collect(Collectors.groupingBy(x -> x.getVenta().getId()));
        Map<Long, Pagos> latestPayments = new HashMap<>();
        Set<Long> ventasConIntentoPago = new HashSet<>();
        if (!ids.isEmpty()) {
            pagos.findAllByVentaIdInOrderByCreatedAtDesc(ids).forEach(pago -> {
                Long saleId = pago.getVenta().getId();
                latestPayments.putIfAbsent(saleId, pago);
                ventasConIntentoPago.add(saleId);
            });
        }
        return new Data(result, grouped, latestPayments, ventasConIntentoPago);
    }

    @Transactional(readOnly = true)
    public Data list(int page) {
        return list(page, null, null, null, null);
    }

    @Transactional(readOnly = true)
    public byte[] generarComprobantePdf(Long id) throws IOException {
        Venta venta = ventas.findForReceiptById(id)
                .orElseThrow(() -> new NoSuchElementException("La venta no existe"));
        if (!"confirmada".equalsIgnoreCase(venta.getEstado())) {
            throw new IllegalStateException("Solo se puede descargar el comprobante de una venta confirmada");
        }

        Empresa empresa = venta.getAlmacen().getEmpresa();
        Persona personaCliente = venta.getCliente().getPersona();
        List<BoletaPdfGenerator.Linea> lineas = detalles.findAllByVentaIdOrderByProductoNombreAsc(id).stream()
                .map(detalle -> new BoletaPdfGenerator.Linea(
                        detalle.getDescripcion() != null ? detalle.getDescripcion()
                                : detalle.getProducto() != null ? detalle.getProducto().getNombre() : "Item de venta",
                        detalle.getProducto() != null ? detalle.getProducto().getCodigo() : null,
                        detalle.getProducto() != null && detalle.getProducto().getUnidadMedida() != null
                                ? detalle.getProducto().getUnidadMedida().getCodigo() : "UND",
                        detalle.getCantidad(), detalle.getPrecioFinalUnitario(), detalle.getImporteTotalLinea()))
                .toList();

        if (lineas.isEmpty()) {
            throw new IllegalStateException("La venta no tiene productos para incluir en el comprobante");
        }

        BoletaPdfGenerator.DatosBoleta datos = new BoletaPdfGenerator.DatosBoleta(
                venta.getCodigo(), venta.getFecha(), venta.getTipoDocumento(), venta.getSerieDocumento(),
                venta.getNumeroDocumento(), venta.getFormaPago(),
                empresa.getRazonSocial(), empresa.getRuc(),
                firstNonBlank(empresa.getDireccionFiscal(), venta.getAlmacen().getDireccion()),
                empresa.getTelefono(),
                personaCliente.getNombreMostrado(), personaCliente.getTipoDocumento(), personaCliente.getNumeroDocumento(),
                firstNonBlank(personaCliente.getDireccion(), personaCliente.getDistrito()),
                lineas, venta.getBaseSinIgv(), venta.getIgv(), venta.getTotal(), venta.getObservaciones());
        if ("FACTURA".equalsIgnoreCase(venta.getTipoDocumento())) {
            return facturaPdfGenerator.generar(datos);
        }
        return boletaPdfGenerator.generar(datos);
    }

    private String firstNonBlank(String primary, String fallback) {
        return primary == null || primary.isBlank() ? fallback : primary;
    }

    @Transactional(readOnly = true)
    public VentaForm formForEdit(Long id) {
        Venta venta = ventas.findWithRelationsById(id)
                .orElseThrow(() -> new InventoryBusinessException("Venta inexistente"));
        pending(venta, "editar");
        requireNoPaymentLink(venta.getId());
        VentaForm form = new VentaForm();
        form.setClienteId(venta.getCliente().getId());
        form.setAlmacenId(venta.getAlmacen().getId());
        form.setVendedorId(venta.getVendedor() == null ? null : venta.getVendedor().getId());
        form.setFecha(venta.getFecha());
        form.setTipoDocumento(venta.getTipoDocumento());
        form.setSerieDocumento(venta.getSerieDocumento());
        form.setNumeroDocumento(venta.getNumeroDocumento());
        form.setFormaPago(venta.getFormaPago());
        form.setObservaciones(venta.getObservaciones());
        form.setDetalles(detalles.findAllByVentaIdOrderByProductoNombreAsc(id).stream().map(d -> {
            VentaItemForm item = new VentaItemForm();
            item.setProductoId(d.getProducto().getId());
            item.setCantidad(d.getCantidad());
            item.setPrecioFinalUnitario(d.getPrecioFinalUnitario());
            return item;
        }).toList());
        return form;
    }

    @Transactional(readOnly = true)
    public List<Cliente> clientes() {
        return clientes.search("");
    }

    @Transactional(readOnly = true)
    public List<Almacen> almacenes() {
        return almacenes.findAllByActivoTrueOrderByNombreAsc();
    }

    @Transactional(readOnly = true)
    public List<Empleado> vendedores() {
        return empleados.findAllByActivoTrueOrderByPersonaNombreMostradoAsc();
    }

    @Transactional(readOnly = true)
    public List<Producto> productosVendibles() {
        return productos.findAllByActivoTrueOrderByNombreAsc().stream()
                .filter(this::isSellable).toList();
    }

    @Transactional
    public Long create(VentaForm form) {
        validate(form, null);
        Venta venta = new Venta();
        venta.setCodigo(generateCode());
        venta.setEstado("pendiente");
        venta.setUsuario(currentUser.requireCurrentUser());
        apply(venta, form);
        venta = ventas.save(venta);
        saveDetails(venta, form);
        if (!form.isGuardarPendiente()) {
            detalles.flush();
            EmisionVentaForm emision = new EmisionVentaForm();
            emision.setCuentaFinancieraId(form.getCuentaFinancieraId());
            emision.setFechaVencimiento(form.getFechaVencimiento());
            issueInternal(venta, emision);
        }
        return venta.getId();
    }

    @Transactional
    public void update(Long id, VentaForm form) {
        Venta venta = ventas.findByIdForUpdate(id)
                .orElseThrow(() -> new InventoryBusinessException("Venta inexistente"));
        pending(venta, "editar");
        requireNoPaymentLink(venta.getId());
        validate(form, id);
        apply(venta, form);
        ventas.save(venta);
        detalles.deleteAllByVentaId(id);
        detalles.flush();
        saveDetails(venta, form);
    }

    @Transactional
    public void cancel(Long id) {
        Venta venta = ventas.findByIdForUpdate(id)
                .orElseThrow(() -> new InventoryBusinessException("Venta inexistente"));
        pending(venta, "anular");
        requireNoPaymentLink(venta.getId());
        venta.setEstado("anulada");
        ventas.save(venta);
    }

    @Transactional
    public void issue(Long id, EmisionVentaForm form) {
        Venta venta = ventas.findByIdForUpdate(id)
                .orElseThrow(() -> new InventoryBusinessException("Venta inexistente"));
        pending(venta, "emitir");
        requireNoPaymentLink(venta.getId());
        issueInternal(venta, form);
    }

    @Transactional(readOnly = true)
    public BigDecimal stockDisponible(Long almacenId, Long productoId) {
        if (almacenId == null || productoId == null) return BigDecimal.ZERO;
        return stock.findOneByAlmacenIdAndProductoId(almacenId, productoId)
                .map(x -> x.getCantidad() == null ? BigDecimal.ZERO : x.getCantidad())
                .orElse(BigDecimal.ZERO);
    }

    @Transactional
    public boolean confirmarPagoMercadoPago(Long ventaId, Pagos pago) {
        Venta venta = ventas.findByIdForUpdate(ventaId)
                .orElseThrow(() -> new InventoryBusinessException("Venta inexistente"));
        if (pago.getVenta() == null || !pago.getVenta().getId().equals(ventaId)
                || !"approved".equalsIgnoreCase(pago.getStatusMp()))
            throw new InventoryBusinessException("El pago no está aprobado o no corresponde a esta venta");
        if (!"pendiente".equals(venta.getEstado())) return false;
        CommercialDocumentRules.customer(venta.getTipoDocumento(), venta.getCliente());
        if (!"contado".equals(venta.getFormaPago()))
            throw new InventoryBusinessException("Mercado Pago solo puede confirmar ventas al contado");

        List<VentaDetalle> items = detalles.findAllByVentaIdOrderByProductoNombreAsc(venta.getId());
        if (items.isEmpty()) throw new InventoryBusinessException("La venta no tiene productos");
        for (VentaDetalle item : items) {
            if (item.getProducto() == null)
                throw new InventoryBusinessException("La venta contiene un detalle sin producto");
            stockMovements.register(new StockMovementCommand(
                    venta.getAlmacen().getId(), item.getProducto().getId(), "VENTA_SALIDA",
                    item.getCantidad(), venta.getCodigo(), "comercial.ventas", venta.getId(),
                    "Confirmación de pago Mercado Pago " + pago.getPaymentId()));
        }
        finanzas.registrarVentaMercadoPago(venta, pago);
        venta.setEstado("confirmada");
        ventas.save(venta);
        return true;
    }

    private void issueInternal(Venta venta, EmisionVentaForm form) {
        CommercialDocumentRules.customer(venta.getTipoDocumento(), venta.getCliente());
        if (form == null) throw new InventoryBusinessException("Complete los datos de emisión");
        if ("contado".equals(venta.getFormaPago()) && form.getCuentaFinancieraId() == null)
            throw new InventoryBusinessException("Seleccione la cuenta donde ingresará el pago");
        if ("credito".equals(venta.getFormaPago()) && form.getFechaVencimiento() == null)
            throw new InventoryBusinessException("Indique la fecha de vencimiento del crédito");
        List<VentaDetalle> items = detalles.findAllByVentaIdOrderByProductoNombreAsc(venta.getId());
        if (items.isEmpty()) throw new InventoryBusinessException("La venta no tiene productos");

        // La salida valida y bloquea cada existencia. Cualquier fallo revierte toda la emisión.
        for (VentaDetalle item : items) {
            if (item.getProducto() == null)
                throw new InventoryBusinessException("La venta contiene un detalle sin producto");
            stockMovements.register(new StockMovementCommand(
                    venta.getAlmacen().getId(), item.getProducto().getId(), "VENTA_SALIDA",
                    item.getCantidad(), venta.getCodigo(), "comercial.ventas", venta.getId(),
                    venta.getObservaciones()));
        }

        if ("contado".equals(venta.getFormaPago()))
            finanzas.registrarVentaContado(venta, form.getCuentaFinancieraId());
        else
            finanzas.crearCuentaPorCobrar(venta, form.getFechaVencimiento());

        venta.setEstado("confirmada");
        ventas.save(venta);
    }

    private void apply(Venta venta, VentaForm form) {
        Cliente cliente = clientes.findById(form.getClienteId())
                .orElseThrow(() -> new InventoryBusinessException("Cliente inexistente"));
        CommercialDocumentRules.customer(form.getTipoDocumento(), cliente);
        Almacen almacen = almacenes.findById(form.getAlmacenId())
                .orElseThrow(() -> new InventoryBusinessException("Almacén inexistente"));
        Empleado vendedor = form.getVendedorId() == null ? null : empleados.findById(form.getVendedorId())
                .orElseThrow(() -> new InventoryBusinessException("Vendedor inexistente"));
        List<Producto> selected = loadProducts(form);
        BigDecimal total = form.getDetalles().stream()
                .map(i -> i.getCantidad().multiply(i.getPrecioFinalUnitario()).setScale(2, RoundingMode.HALF_UP))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal net = total.divide(new BigDecimal("1.18"), 2, RoundingMode.HALF_UP);

        venta.setCliente(cliente);
        venta.setAlmacen(almacen);
        venta.setVendedor(vendedor);
        venta.setFecha(form.getFecha());
        venta.setTipoVenta(saleType(selected));
        venta.setTipoDocumento(form.getTipoDocumento().trim().toUpperCase(Locale.ROOT));
        venta.setSerieDocumento(clean(form.getSerieDocumento()));
        venta.setNumeroDocumento(clean(form.getNumeroDocumento()));
        venta.setFormaPago(form.getFormaPago());
        venta.setMoneda("PEN");
        venta.setBaseSinIgv(net);
        venta.setIgv(total.subtract(net));
        venta.setTotal(total);
        venta.setObservaciones(clean(form.getObservaciones()));
    }

    private void saveDetails(Venta venta, VentaForm form) {
        Map<Long, Producto> selected = loadProducts(form).stream()
                .collect(Collectors.toMap(Producto::getId, x -> x));
        for (VentaItemForm item : form.getDetalles()) {
            Producto producto = selected.get(item.getProductoId());
            VentaDetalle detalle = new VentaDetalle();
            detalle.setVenta(venta);
            detalle.setProducto(producto);
            detalle.setDescripcion(producto.getNombre());
            detalle.setCantidad(item.getCantidad());
            detalle.setPrecioFinalUnitario(item.getPrecioFinalUnitario());
            detalle.setImporteTotalLinea(item.getCantidad().multiply(item.getPrecioFinalUnitario())
                    .setScale(2, RoundingMode.HALF_UP));
            detalles.save(detalle);
        }
    }

    private void validate(VentaForm form, Long excludeId) {
        if (form == null) throw new InventoryBusinessException("Complete los datos de la venta");
        CommercialDocumentRules.reference(form.getTipoDocumento(), form.getSerieDocumento(), form.getNumeroDocumento());
        if (!"contado".equals(form.getFormaPago()) && !"credito".equals(form.getFormaPago()))
            throw new InventoryBusinessException("Forma de pago inválida");
        if (form.getDetalles() == null || form.getDetalles().isEmpty())
            throw new InventoryBusinessException("Agregue al menos un producto");
        Set<Long> unique = new HashSet<>();
        for (VentaItemForm item : form.getDetalles()) {
            if (item == null || item.getProductoId() == null || item.getCantidad() == null || item.getPrecioFinalUnitario() == null
                    || item.getCantidad().signum() <= 0 || item.getPrecioFinalUnitario().signum() <= 0)
                throw new InventoryBusinessException("Complete correctamente todos los productos");
            if (!unique.add(item.getProductoId())) throw new InventoryBusinessException("No repita productos");
        }
        String numero = clean(form.getNumeroDocumento());
        if (numero != null && ventas.existsDocumento(value(form.getTipoDocumento()), value(form.getSerieDocumento()),
                numero, excludeId == null ? -1L : excludeId))
            throw new InventoryBusinessException("El comprobante ya está registrado");
        loadProducts(form);
    }

    private List<Producto> loadProducts(VentaForm form) {
        return form.getDetalles().stream().map(item -> {
            Producto producto = productos.findById(item.getProductoId())
                    .orElseThrow(() -> new InventoryBusinessException("Producto inexistente"));
            if (!Boolean.TRUE.equals(producto.getActivo()))
                throw new InventoryBusinessException("El producto " + producto.getNombre() + " está inactivo");
            if (!isSellable(producto))
                throw new InventoryBusinessException(producto.getNombre() + " no es un bloque ni agregado vendible");
            com.bulcartech.web.services.inventario.InventoryQuantityRules.validate(producto, item.getCantidad());
            return producto;
        }).toList();
    }

    private boolean isSellable(Producto product) {
        return product.getCategoria() != null && Set.of("producto_terminado", "agregado")
                .contains(product.getCategoria().getTipo());
    }

    private String saleType(List<Producto> products) {
        boolean aggregates = products.stream().anyMatch(p -> "agregado".equals(p.getCategoria().getTipo()));
        boolean blocks = products.stream().anyMatch(p -> "producto_terminado".equals(p.getCategoria().getTipo()));
        return aggregates && blocks ? "mixto" : aggregates ? "agregados" : "bloques";
    }

    private void pending(Venta venta, String action) {
        if (!"pendiente".equals(venta.getEstado()))
            throw new InventoryBusinessException("Solo puede " + action + " ventas pendientes");
    }

    private void requireNoPaymentLink(Long ventaId) {
        if (pagos.existsByVentaId(ventaId)
                || pagos.findFirstByVentaIdAndStatusMpInOrderByCreatedAtDesc(ventaId, INTENTOS_PAGO_ACTIVOS).isPresent())
            throw new InventoryBusinessException("La venta ya tiene un intento de Mercado Pago; continúe ese flujo antes de modificarla, anularla o emitirla por otra vía");
    }

    private String generateCode() {
        return "VTA-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + UUID.randomUUID().toString().substring(0, 4);
    }

    private String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private String value(String value) {
        String cleaned = clean(value);
        return cleaned == null ? "" : cleaned;
    }
}

package com.bulcartech.web.services.finanzas;

import com.bulcartech.web.dto.finanzas.*;
import com.bulcartech.web.entities.finanzas.*;
import com.bulcartech.web.entities.general.Almacen;
import com.bulcartech.web.entities.terceros.*;
import com.bulcartech.web.repositories.*;
import com.bulcartech.web.security.CurrentUserService;
import com.bulcartech.web.services.inventario.InventoryBusinessException;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class GastoService {
    public record Data(Page<Gasto> gastos, Map<Long, List<GastoDetalle>> detalles) {}

    private final GastoRepository gastos;
    private final GastoDetalleRepository detalles;
    private final CategoriaGastoRepository categorias;
    private final ProveedorRepository proveedores;
    private final AlmacenRepository almacenes;
    private final EmpleadoRepository empleados;
    private final CurrentUserService currentUser;
    private final FinanzasService finanzas;

    public GastoService(GastoRepository gastos, GastoDetalleRepository detalles,
                        CategoriaGastoRepository categorias, ProveedorRepository proveedores,
                        AlmacenRepository almacenes, EmpleadoRepository empleados,
                        CurrentUserService currentUser, FinanzasService finanzas) {
        this.gastos = gastos; this.detalles = detalles; this.categorias = categorias;
        this.proveedores = proveedores; this.almacenes = almacenes; this.empleados = empleados;
        this.currentUser = currentUser; this.finanzas = finanzas;
    }

    @Transactional(readOnly = true)
    public Data list(int page) {
        Page<Gasto> result = gastos.findAll(PageRequest.of(Math.max(0, page), 20,
                Sort.by(Sort.Order.desc("fecha"), Sort.Order.desc("id"))));
        List<Long> ids = result.getContent().stream().map(Gasto::getId).toList();
        Map<Long, List<GastoDetalle>> grouped = ids.isEmpty() ? Map.of() :
                detalles.findAllByGastoIdIn(ids).stream().collect(Collectors.groupingBy(x -> x.getGasto().getId()));
        return new Data(result, grouped);
    }

    @Transactional(readOnly = true)
    public List<CategoriaGasto> categorias() { return categorias.findAllByOrderByNombreAsc(); }
    @Transactional(readOnly = true)
    public List<Proveedor> proveedores() { return proveedores.search(""); }
    @Transactional(readOnly = true)
    public List<Almacen> almacenes() { return almacenes.findAllByActivoTrueOrderByNombreAsc(); }
    @Transactional(readOnly = true)
    public List<Empleado> responsables() { return empleados.findAllByActivoTrueOrderByPersonaNombreMostradoAsc(); }

    @Transactional(readOnly = true)
    public GastoForm formForEdit(Long id) {
        Gasto gasto = gastos.findWithRelationsById(id)
                .orElseThrow(() -> new InventoryBusinessException("Gasto inexistente"));
        pending(gasto, "editar");
        GastoForm form = new GastoForm();
        form.setCategoriaGastoId(gasto.getCategoriaGasto().getId());
        form.setAlmacenId(gasto.getAlmacen().getId());
        form.setResponsableId(gasto.getRegistradoPor() == null ? null : gasto.getRegistradoPor().getId());
        form.setProveedorId(gasto.getProveedor() == null ? null : gasto.getProveedor().getId());
        form.setFecha(gasto.getFecha()); form.setTipoDocumento(gasto.getTipoDocumento());
        form.setNumeroDocumento(gasto.getNumeroDocumento()); form.setFormaPago(gasto.getFormaPago());
        form.setObservaciones(gasto.getObservaciones()); form.setGuardarPendiente(true);
        form.setDetalles(detalles.findAllByGastoIdOrderByIdAsc(id).stream().map(d -> {
            GastoItemForm item = new GastoItemForm();
            item.setDescripcion(d.getDescripcion()); item.setCantidad(d.getCantidad());
            item.setImporteTotalLinea(d.getImporteTotalLinea());
            return item;
        }).toList());
        return form;
    }

    @Transactional
    public Long create(GastoForm form) {
        validate(form, null);
        Gasto gasto = new Gasto();
        gasto.setCodigo(generateCode()); gasto.setEstado("pendiente");
        gasto.setUsuario(currentUser.requireCurrentUser());
        apply(gasto, form);
        gasto = gastos.save(gasto);
        saveDetails(gasto, form);
        if (!form.isGuardarPendiente()) {
            ConfirmacionGastoForm confirmation = new ConfirmacionGastoForm();
            confirmation.setCuentaFinancieraId(form.getCuentaFinancieraId());
            confirmation.setFechaVencimiento(form.getFechaVencimiento());
            confirmInternal(gasto, confirmation);
        }
        return gasto.getId();
    }

    @Transactional
    public void update(Long id, GastoForm form) {
        Gasto gasto = locked(id); pending(gasto, "editar"); validate(form, id);
        apply(gasto, form); gastos.save(gasto);
        detalles.deleteAllByGastoId(id); detalles.flush(); saveDetails(gasto, form);
    }

    @Transactional
    public void confirm(Long id, ConfirmacionGastoForm form) {
        Gasto gasto = locked(id); pending(gasto, "confirmar"); confirmInternal(gasto, form);
    }

    @Transactional
    public void cancel(Long id) {
        Gasto gasto = locked(id); pending(gasto, "anular");
        gasto.setEstado("anulado"); gastos.save(gasto);
    }

    private void confirmInternal(Gasto gasto, ConfirmacionGastoForm form) {
        if ("contado".equals(gasto.getFormaPago()))
            finanzas.registrarGastoContado(gasto, form.getCuentaFinancieraId());
        else
            finanzas.crearCuentaPorPagar(gasto, form.getFechaVencimiento());
        gasto.setEstado("confirmado"); gastos.save(gasto);
    }

    private void apply(Gasto gasto, GastoForm form) {
        CategoriaGasto categoria = categorias.findById(form.getCategoriaGastoId())
                .orElseThrow(() -> new InventoryBusinessException("Categoría inexistente"));
        Almacen almacen = almacenes.findById(form.getAlmacenId())
                .orElseThrow(() -> new InventoryBusinessException("Almacén inexistente"));
        Empleado responsable = form.getResponsableId() == null ? null : empleados.findById(form.getResponsableId())
                .orElseThrow(() -> new InventoryBusinessException("Responsable inexistente"));
        Proveedor proveedor = form.getProveedorId() == null ? null : proveedores.findById(form.getProveedorId())
                .orElseThrow(() -> new InventoryBusinessException("Proveedor inexistente"));
        BigDecimal total = form.getDetalles().stream().map(GastoItemForm::getImporteTotalLinea)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        gasto.setCategoriaGasto(categoria); gasto.setAlmacen(almacen); gasto.setRegistradoPor(responsable);
        gasto.setProveedor(proveedor); gasto.setFecha(form.getFecha()); gasto.setFormaPago(form.getFormaPago());
        gasto.setTipoDocumento(clean(form.getTipoDocumento())); gasto.setNumeroDocumento(clean(form.getNumeroDocumento()));
        gasto.setMontoTotal(total); gasto.setObservaciones(clean(form.getObservaciones()));
    }

    private void saveDetails(Gasto gasto, GastoForm form) {
        for (GastoItemForm item : form.getDetalles()) {
            GastoDetalle detail = new GastoDetalle(); detail.setGasto(gasto);
            detail.setDescripcion(item.getDescripcion().trim()); detail.setCantidad(item.getCantidad());
            detail.setImporteTotalLinea(item.getImporteTotalLinea()); detalles.save(detail);
        }
    }

    private void validate(GastoForm form, Long excludeId) {
        if (!Set.of("contado", "credito").contains(form.getFormaPago()))
            throw new InventoryBusinessException("Forma de pago inválida");
        if (form.getDetalles() == null || form.getDetalles().isEmpty())
            throw new InventoryBusinessException("Agregue al menos un detalle");
        for (GastoItemForm item : form.getDetalles()) {
            if (item.getDescripcion() == null || item.getDescripcion().isBlank()
                    || item.getCantidad() == null || item.getCantidad().signum() <= 0
                    || item.getImporteTotalLinea() == null || item.getImporteTotalLinea().signum() <= 0)
                throw new InventoryBusinessException("Complete correctamente todos los detalles");
        }
        String number = clean(form.getNumeroDocumento());
        if (number != null && gastos.existsDocumento(form.getProveedorId() == null ? -1L : form.getProveedorId(),
                value(form.getTipoDocumento()), number, excludeId == null ? -1L : excludeId))
            throw new InventoryBusinessException("El comprobante ya está registrado");
    }

    private Gasto locked(Long id) { return gastos.findByIdForUpdate(id)
            .orElseThrow(() -> new InventoryBusinessException("Gasto inexistente")); }
    private void pending(Gasto gasto, String action) {
        if (!"pendiente".equals(gasto.getEstado()))
            throw new InventoryBusinessException("Solo puede " + action + " gastos pendientes");
    }
    private String generateCode() { return "GTO-" + LocalDateTime.now()
            .format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + UUID.randomUUID().toString().substring(0, 4); }
    private String clean(String value) { return value == null || value.isBlank() ? null : value.trim(); }
    private String value(String value) { String v = clean(value); return v == null ? "" : v; }
}

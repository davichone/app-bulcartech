package com.bulcartech.web.services.produccion;

import com.bulcartech.web.dto.inventario.StockMovementCommand;
import com.bulcartech.web.dto.produccion.*;
import com.bulcartech.web.entities.general.Almacen;
import com.bulcartech.web.entities.inventario.Producto;
import com.bulcartech.web.entities.produccion.*;
import com.bulcartech.web.entities.terceros.Empleado;
import com.bulcartech.web.repositories.*;
import com.bulcartech.web.security.CurrentUserService;
import com.bulcartech.web.services.inventario.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.*;
import java.time.*;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ProduccionService {
    public record Resumen(long buenos, long rechazados, BigDecimal horas, BigDecimal merma, BigDecimal productividad,
                          LocalDate desde, LocalDate hasta) {
    }

    public record Data(Page<RegistroProduccion> registros, Map<Long, List<ProduccionDetalle>> detalles,
                       Map<Long, List<ProduccionConsumo>> consumos, Resumen resumen) {
    }

    private final RegistroProduccionRepository registros;
    private final ProduccionDetalleRepository detalles;
    private final ProduccionConsumoRepository consumos;
    private final AlmacenRepository almacenes;
    private final EmpleadoRepository empleados;
    private final ProductoRepository productos;
    private final StockMovementService movimientos;
    private final CurrentUserService usuario;

    public ProduccionService(RegistroProduccionRepository r, ProduccionDetalleRepository d, ProduccionConsumoRepository c, AlmacenRepository a, EmpleadoRepository e, ProductoRepository p, StockMovementService m, CurrentUserService u) {
        registros = r;
        detalles = d;
        consumos = c;
        almacenes = a;
        empleados = e;
        productos = p;
        movimientos = m;
        usuario = u;
    }

    @Transactional(readOnly = true)
    public Data list(int page, Long productoId, LocalDate desde, LocalDate hasta) {
        Page<RegistroProduccion> rs = registros.buscar(productoId, desde, hasta, PageRequest.of(Math.max(page, 0), 30, Sort.by(Sort.Order.desc("fecha"), Sort.Order.desc("id"))));

        List<Long> ids = rs.getContent().stream().map(RegistroProduccion::getId).toList();

        List<ProduccionDetalle> ds = ids.isEmpty() ? List.of() : detalles.findAllByRegistroIdIn(ids);
        Map<Long, List<ProduccionDetalle>> dm = ds.stream().collect(Collectors.groupingBy(x -> x.getRegistro().getId()));
        List<Long> did = ds.stream().map(ProduccionDetalle::getId).toList();
        Map<Long, List<ProduccionConsumo>> cm = did.isEmpty() ? Map.of() : consumos.findAllByProduccionDetalleIdIn(did).stream().collect(Collectors.groupingBy(x -> x.getProduccionDetalle().getId()));
        LocalDate summaryFrom = desde == null ? LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)) : desde;
        LocalDate summaryTo = hasta == null ? LocalDate.now() : hasta;
        List<Object[]> summaryRows = registros.resumen(productoId, summaryFrom, summaryTo);
        Object[] raw = summaryRows.isEmpty()
                ? new Object[]{0L, 0L, BigDecimal.ZERO}
                : summaryRows.getFirst();
        long buenos = ((Number) raw[0]).longValue(), rechazados = ((Number) raw[1]).longValue();
        BigDecimal horas = raw[2] instanceof BigDecimal b ? b : new BigDecimal(raw[2].toString());
        long total = buenos + rechazados;
        BigDecimal merma = total == 0 ? BigDecimal.ZERO : BigDecimal.valueOf(rechazados).multiply(BigDecimal.valueOf(100)).divide(BigDecimal.valueOf(total), 1, RoundingMode.HALF_UP);
        BigDecimal productividad = horas.signum() == 0 ? BigDecimal.ZERO : BigDecimal.valueOf(buenos).divide(horas, 1, RoundingMode.HALF_UP);
        return new Data(rs, dm, cm, new Resumen(buenos, rechazados, horas, merma, productividad, summaryFrom, summaryTo));
    }

    @Transactional(readOnly = true)
    public Data list(int page) {
        return list(page, null, null, null);
    }

    public List<Almacen> almacenes() {
        return almacenes.findAllByActivoTrueOrderByNombreAsc();
    }

    public List<Empleado> responsables() {
        return empleados.findAllByActivoTrueOrderByPersonaNombreCompletoAsc();
    }

    public List<Producto> terminados() {
        return productos.findAllByActivoTrueAndCategoriaTipoOrderByNombreAsc("producto_terminado");
    }

    public List<Producto> insumos() {
        return productos.findAllByActivoTrueOrderByNombreAsc();
    }

    @Transactional
    public void create(ProduccionForm f) {
        validate(f);
        Almacen a = almacenes.findById(f.getAlmacenId()).orElseThrow(() -> new InventoryBusinessException("El almacén no existe"));
        Producto terminado = productos.findById(f.getProductoId()).orElseThrow(() -> new InventoryBusinessException("El producto no existe"));
        if (terminado.getCategoria() == null || !"producto_terminado".equals(terminado.getCategoria().getTipo()))
            throw new InventoryBusinessException("El producto no es terminado");
        Empleado responsable = f.getResponsableId() == null ? null : empleados.findById(f.getResponsableId()).orElseThrow(() -> new InventoryBusinessException("El responsable no existe"));
        RegistroProduccion r = new RegistroProduccion();
        r.setAlmacen(a);
        r.setFecha(f.getFecha());
        r.setHoras(f.getHoras());
        r.setResponsable(responsable);
        r.setObservaciones(clean(f.getObservaciones()));
        r.setUsuario(usuario.requireCurrentUser());
        r = registros.save(r);
        ProduccionDetalle d = new ProduccionDetalle();
        d.setRegistro(r);
        d.setProducto(terminado);
        d.setCantidadBuena(f.getCantidadBuena());
        d.setCantidadRechazada(f.getCantidadRechazada());
        d.setMotivoRechazo(clean(f.getMotivoRechazo()));
        d = detalles.save(d);
        String ref = "PRO-%06d".formatted(r.getId());
        for (ConsumoForm i : f.getConsumos().stream().sorted(Comparator.comparing(ConsumoForm::getProductoId)).toList()) {
            Producto p = productos.findById(i.getProductoId()).orElseThrow(() -> new InventoryBusinessException("Un insumo no existe"));
            ProduccionConsumo c = new ProduccionConsumo();
            c.setProduccionDetalle(d);
            c.setInsumo(p);
            c.setCantidadConsumida(i.getCantidad());
            consumos.save(c);
            movimientos.register(new StockMovementCommand(a.getId(), p.getId(), "PRODUCCION_CONSUMO", i.getCantidad(), ref, "produccion.registros_produccion", r.getId(), r.getObservaciones()));
        }
        if (f.getCantidadBuena() > 0)
            movimientos.register(new StockMovementCommand(a.getId(), terminado.getId(), "PRODUCCION_ENTRADA", BigDecimal.valueOf(f.getCantidadBuena()), ref, "produccion.registros_produccion", r.getId(), r.getObservaciones()));
    }

    private void validate(ProduccionForm f) {
        if (f.getHoras() == null || f.getHoras().signum() <= 0)
            throw new InventoryBusinessException("Ingrese las horas trabajadas");
        if ((f.getCantidadBuena() == null ? 0 : f.getCantidadBuena()) + (f.getCantidadRechazada() == null ? 0 : f.getCantidadRechazada()) <= 0)
            throw new InventoryBusinessException("Registre producción buena o rechazada");
        if (f.getCantidadRechazada() != null && f.getCantidadRechazada() > 0 && (f.getMotivoRechazo() == null || f.getMotivoRechazo().isBlank()))
            throw new InventoryBusinessException("Indique el motivo del rechazo");
        if (f.getConsumos() == null || f.getConsumos().isEmpty())
            throw new InventoryBusinessException("Agregue al menos un insumo");
        Set<Long> s = new HashSet<>();
        for (ConsumoForm i : f.getConsumos()) {
            if (i.getProductoId() == null || i.getCantidad() == null || i.getCantidad().signum() <= 0)
                throw new InventoryBusinessException("Complete los consumos");
            if (!s.add(i.getProductoId())) throw new InventoryBusinessException("No repita insumos");
        }
    }

    private String clean(String v) {
        return v == null || v.isBlank() ? null : v.trim();
    }
}

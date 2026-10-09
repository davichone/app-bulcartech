package com.bulcartech.web.services.extraccion;

import com.bulcartech.web.dto.extraccion.ExtraccionDetalleForm;
import com.bulcartech.web.dto.extraccion.ExtraccionForm;
import com.bulcartech.web.dto.inventario.StockMovementCommand;
import com.bulcartech.web.entities.extraccion.ExtraccionDetalle;
import com.bulcartech.web.entities.extraccion.RegistroExtraccion;
import com.bulcartech.web.entities.general.Almacen;
import com.bulcartech.web.entities.general.Cantera;
import com.bulcartech.web.entities.inventario.Producto;
import com.bulcartech.web.entities.maquinaria.Maquina;
import com.bulcartech.web.entities.terceros.Empleado;
import com.bulcartech.web.repositories.AlmacenRepository;
import com.bulcartech.web.repositories.CanteraRepository;
import com.bulcartech.web.repositories.EmpleadoRepository;
import com.bulcartech.web.repositories.ExtraccionDetalleRepository;
import com.bulcartech.web.repositories.MaquinaRepository;
import com.bulcartech.web.repositories.ProductoRepository;
import com.bulcartech.web.repositories.RegistroExtraccionRepository;
import com.bulcartech.web.security.CurrentUserService;
import com.bulcartech.web.services.inventario.InventoryBusinessException;
import com.bulcartech.web.services.inventario.StockMovementService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ExtraccionService {
    public record Resumen(BigDecimal volumenM3, long registros, long productos, long canteras,
                          LocalDate desde, LocalDate hasta) {}
    public record Data(Page<RegistroExtraccion> registros, Map<Long, List<ExtraccionDetalle>> detalles,
                       Resumen resumen) {}

    private final RegistroExtraccionRepository registros;
    private final ExtraccionDetalleRepository detalles;
    private final CanteraRepository canteras;
    private final AlmacenRepository almacenes;
    private final ProductoRepository productos;
    private final EmpleadoRepository empleados;
    private final MaquinaRepository maquinas;
    private final StockMovementService movimientos;
    private final CurrentUserService usuario;

    public ExtraccionService(RegistroExtraccionRepository registros, ExtraccionDetalleRepository detalles,
                            CanteraRepository canteras, AlmacenRepository almacenes, ProductoRepository productos,
                            EmpleadoRepository empleados, MaquinaRepository maquinas,
                            StockMovementService movimientos, CurrentUserService usuario) {
        this.registros = registros;
        this.detalles = detalles;
        this.canteras = canteras;
        this.almacenes = almacenes;
        this.productos = productos;
        this.empleados = empleados;
        this.maquinas = maquinas;
        this.movimientos = movimientos;
        this.usuario = usuario;
    }

    @Transactional(readOnly = true)
    public Data search(LocalDate desde, LocalDate hasta, Long canteraId, Long almacenId,
                       Long productoId, int page, boolean historial) {
        Page<RegistroExtraccion> result = registros.search(desde, hasta, canteraId, almacenId, productoId,
                PageRequest.of(historial ? Math.max(page, 0) : 0, 30,
                        Sort.by(Sort.Order.desc("fecha"), Sort.Order.desc("id"))));
        List<Long> ids = result.getContent().stream().map(RegistroExtraccion::getId).toList();
        Map<Long, List<ExtraccionDetalle>> porRegistro = ids.isEmpty() ? Map.of()
                : detalles.findAllByRegistroIdInOrderByIdAsc(ids).stream()
                        .collect(Collectors.groupingBy(detalle -> detalle.getRegistro().getId()));
        LocalDate resumenHasta = hasta == null ? LocalDate.now() : hasta;
        LocalDate resumenDesde = desde == null
                ? resumenHasta.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)) : desde;
        List<Object[]> filas = registros.resumen(resumenDesde, resumenHasta, canteraId, almacenId, productoId);
        Object[] valores = filas.isEmpty() ? new Object[]{0L, 0L, 0L, BigDecimal.ZERO} : filas.getFirst();
        Resumen resumen = new Resumen(new BigDecimal(valores[3].toString()),
                ((Number) valores[0]).longValue(), ((Number) valores[1]).longValue(),
                ((Number) valores[2]).longValue(), resumenDesde, resumenHasta);
        return new Data(result, porRegistro, resumen);
    }

    public List<Cantera> canteras() { return canteras.findAllByActivoTrueOrderByNombreAsc(); }
    public List<Almacen> almacenes() { return almacenes.findAllByActivoTrueOrderByNombreAsc(); }
    @Transactional(readOnly = true)
    public List<Producto> productos() {
        return productos.findAllByActivoTrueAndCategoriaTipoOrderByNombreAsc("agregado").stream()
                .filter(p -> p.getUnidadMedida() != null && "M3".equalsIgnoreCase(p.getUnidadMedida().getCodigo()))
                .toList();
    }
    public List<Empleado> operadores() { return empleados.findAllByActivoTrueOrderByPersonaNombreMostradoAsc(); }
    public List<Maquina> maquinas() { return maquinas.findAllByActivoTrueOrderByCodigoAsc(); }

    @Transactional
    public void create(ExtraccionForm form) {
        if (form.getDetalles() == null || form.getDetalles().isEmpty()) {
            throw new InventoryBusinessException("Agrega al menos un producto");
        }
        Cantera cantera = canteras.findById(form.getCanteraId())
                .orElseThrow(() -> new InventoryBusinessException("La cantera no existe"));
        Almacen almacen = almacenes.findById(form.getAlmacenDestinoId())
                .orElseThrow(() -> new InventoryBusinessException("El almacén no existe"));
        if (!Boolean.TRUE.equals(cantera.getActivo()) || !Boolean.TRUE.equals(almacen.getActivo())) {
            throw new InventoryBusinessException("Cantera y almacén deben estar activos");
        }

        Empleado operador = form.getOperadorId() == null ? null : empleados.findById(form.getOperadorId())
                .orElseThrow(() -> new InventoryBusinessException("El operador no existe"));
        Maquina maquina = form.getMaquinaId() == null ? null : maquinas.findById(form.getMaquinaId())
                .orElseThrow(() -> new InventoryBusinessException("La máquina no existe"));

        Set<Long> productosRegistrados = new HashSet<>();
        for (ExtraccionDetalleForm linea : form.getDetalles()) {
            if (linea == null || linea.getProductoId() == null || linea.getCantidad() == null) {
                throw new InventoryBusinessException("Completa producto y cantidad en cada detalle");
            }
            if (!productosRegistrados.add(linea.getProductoId())) {
                throw new InventoryBusinessException("Cada producto debe aparecer una sola vez en la extracción");
            }
            BigDecimal cantidad = linea.getCantidad();
            if (cantidad.signum() <= 0 || cantidad.scale() > 3
                    || cantidad.compareTo(new BigDecimal("100000000000")) >= 0) {
                throw new InventoryBusinessException("La cantidad debe ser positiva y tener como máximo 3 decimales");
            }
        }

        RegistroExtraccion registro = new RegistroExtraccion();
        registro.setCantera(cantera);
        registro.setAlmacenDestino(almacen);
        registro.setOperador(operador);
        registro.setMaquina(maquina);
        registro.setFecha(form.getFecha());
        registro.setObservaciones(clean(form.getObservaciones()));
        registro.setUsuario(usuario.requireCurrentUser());
        registro = registros.save(registro);

        String referencia = "EXT-%06d".formatted(registro.getId());
        for (ExtraccionDetalleForm linea : form.getDetalles()) {
            Producto producto = productos.findById(linea.getProductoId())
                    .orElseThrow(() -> new InventoryBusinessException("El producto no existe"));
            if (!Boolean.TRUE.equals(producto.getActivo()) || producto.getCategoria() == null
                    || !"agregado".equals(producto.getCategoria().getTipo())) {
                throw new InventoryBusinessException("El producto debe estar activo y clasificado como agregado");
            }
            if (producto.getUnidadMedida() == null || !"M3".equalsIgnoreCase(producto.getUnidadMedida().getCodigo())) {
                throw new InventoryBusinessException("La extracción se registra en m³; selecciona un producto con unidad M3");
            }
            ExtraccionDetalle detalle = new ExtraccionDetalle();
            detalle.setRegistro(registro);
            detalle.setProducto(producto);
            detalle.setCantidadExtraida(linea.getCantidad());
            detalles.save(detalle);

            movimientos.register(new StockMovementCommand(almacen.getId(), producto.getId(),
                    "EXTRACCION_ENTRADA", linea.getCantidad(), referencia,
                    "extraccion.registros_extraccion", registro.getId(), registro.getObservaciones()));
        }
    }

    private String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}

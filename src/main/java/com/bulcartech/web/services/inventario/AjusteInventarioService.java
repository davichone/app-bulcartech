package com.bulcartech.web.services.inventario;

import com.bulcartech.web.dto.inventario.*;
import com.bulcartech.web.entities.general.Almacen;
import com.bulcartech.web.entities.inventario.*;
import com.bulcartech.web.repositories.*;
import com.bulcartech.web.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AjusteInventarioService {

    private final AjusteInventarioRepository ajustes;
    private final AjusteDetalleRepository detalles;
    private final AlmacenRepository almacenes;
    private final ProductoRepository productos;
    private final StockMovementService movimientos;
    private final CurrentUserService usuarioActual;


    @Transactional(readOnly = true)
    public Map.Entry<Page<AjusteInventario>, Map<Long, List<AjusteDetalle>>> list(int page) {
        Page<AjusteInventario> result = ajustes.findAll(PageRequest.of(Math.max(0, page), 20, Sort.by(Sort.Order.desc("fecha"), Sort.Order.desc("id"))));
        List<Long> ids = result.getContent().stream().map(AjusteInventario::getId).toList();
        Map<Long, List<AjusteDetalle>> map = ids.isEmpty() ? Map.of() : detalles.findAllByAjusteIdIn(ids).stream().collect(Collectors.groupingBy(d -> d.getAjuste().getId()));
        return Map.entry(result, map);
    }

    @Transactional
    public void create(AjusteForm form) {
        Almacen almacen = almacenes.findById(form.getAlmacenId()).orElseThrow(() -> new InventoryBusinessException("El almacén no existe"));
        if (!Boolean.TRUE.equals(almacen.getActivo())) throw new InventoryBusinessException("El almacén está inactivo");
        validate(form);
        AjusteInventario ajuste = new AjusteInventario();
        ajuste.setAlmacen(almacen);
        ajuste.setFecha(LocalDate.now());
        ajuste.setMotivo(form.getMotivo().trim());
        ajuste.setObservaciones(clean(form.getObservaciones()));
        ajuste.setUsuario(usuarioActual.requireCurrentUser());
        ajuste = ajustes.save(ajuste);
        List<AjusteItemForm> items = form.getDetalles().stream().sorted(Comparator.comparing(AjusteItemForm::getProductoId)).toList();
        for (AjusteItemForm item : items) {
            Producto producto = productos.findById(item.getProductoId()).orElseThrow(() -> new InventoryBusinessException("Un producto no existe"));
            if (!Boolean.TRUE.equals(producto.getActivo()))
                throw new InventoryBusinessException("El producto " + producto.getNombre() + " está inactivo");
            String naturaleza = item.getNaturaleza().toLowerCase(Locale.ROOT);
            AjusteDetalle detalle = new AjusteDetalle();
            detalle.setAjuste(ajuste);
            detalle.setProducto(producto);
            detalle.setNaturaleza(naturaleza);
            detalle.setCantidad(item.getCantidad());
            detalles.save(detalle);
            movimientos.register(new StockMovementCommand(almacen.getId(), producto.getId(), naturaleza.equals("entrada") ? "AJUSTE_ENTRADA" : "AJUSTE_SALIDA", item.getCantidad(), "AJU-%06d".formatted(ajuste.getId()), "inventario.ajustes_inventario", ajuste.getId(), ajuste.getMotivo() + ": " + Objects.toString(ajuste.getObservaciones(), "")));
        }
    }

    private void validate(AjusteForm f) {
        if (f.getDetalles() == null || f.getDetalles().isEmpty())
            throw new InventoryBusinessException("Agregue al menos un producto");
        Set<Long> ids = new HashSet<>();
        for (AjusteItemForm i : f.getDetalles()) {
            if (i.getProductoId() == null || i.getCantidad() == null || i.getCantidad().signum() <= 0)
                throw new InventoryBusinessException("Complete correctamente todos los productos");
            if (i.getNaturaleza() == null || !Set.of("entrada", "salida").contains(i.getNaturaleza()))
                throw new InventoryBusinessException("La naturaleza del ajuste no es válida");
            if (!ids.add(i.getProductoId())) throw new InventoryBusinessException("No repita productos en el ajuste");
        }
    }

    private String clean(String v) {
        return v == null || v.isBlank() ? null : v.trim();
    }
}

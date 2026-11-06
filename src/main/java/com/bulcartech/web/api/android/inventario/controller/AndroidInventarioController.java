package com.bulcartech.web.api.android.inventario.controller;

import com.bulcartech.web.api.android.inventario.dto.AndroidInventarioProductoFormOptionsResponse;
import com.bulcartech.web.api.android.inventario.dto.AndroidInventarioProductoRequest;
import com.bulcartech.web.api.android.inventario.dto.AndroidInventarioProductoResponse;
import com.bulcartech.web.api.android.inventario.dto.AndroidInventarioStockResponse;
import com.bulcartech.web.dto.inventario.ProductoForm;
import com.bulcartech.web.entities.inventario.Producto;
import com.bulcartech.web.services.inventario.ProductoService;
import com.bulcartech.web.services.inventario.StockService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(path = "/api/android/v1/inventario", produces = "application/json")
@PreAuthorize("@viewAccessPolicy.canAccess(authentication, 'ADMIN')")
public class AndroidInventarioController {
    private final ProductoService productoService;
    private final StockService stockService;

    public AndroidInventarioController(ProductoService productoService, StockService stockService) {
        this.productoService = productoService;
        this.stockService = stockService;
    }

    @GetMapping("/productos")
    public List<AndroidInventarioProductoResponse> productos(@RequestParam(defaultValue = "") String search) {
        return productoService.search(search).stream().map(this::productoResponse).toList();
    }

    @GetMapping("/productos/formulario")
    public AndroidInventarioProductoFormOptionsResponse opcionesProducto() {
        var categorias = productoService.categories().stream()
                .map(c -> new AndroidInventarioProductoFormOptionsResponse.CategoriaOption(c.getId(), c.getNombre(), c.getTipo()))
                .toList();
        var unidades = productoService.units().stream()
                .map(u -> new AndroidInventarioProductoFormOptionsResponse.UnidadMedidaOption(u.getId(), u.getCodigo(), u.getNombre()))
                .toList();
        return new AndroidInventarioProductoFormOptionsResponse(categorias, unidades);
    }

    @PostMapping(path = "/productos", consumes = "application/json")
    public ResponseEntity<AndroidInventarioProductoResponse> crearProducto(
            @Valid @RequestBody AndroidInventarioProductoRequest request) {
        ProductoForm form = toForm(request, null);
        Producto created = productoService.save(form);
        return ResponseEntity.status(HttpStatus.CREATED).body(productoResponse(created));
    }

    @PutMapping(path = "/productos/{id}", consumes = "application/json")
    public AndroidInventarioProductoResponse actualizarProducto(@PathVariable Long id,
            @Valid @RequestBody AndroidInventarioProductoRequest request) {
        return productoResponse(productoService.save(toForm(request, id)));
    }

    @GetMapping("/stock")
    public AndroidInventarioStockResponse stock(@RequestParam(defaultValue = "") String search) {
        var almacenes = stockService.activeWarehouses();
        var almacenOptions = almacenes.stream()
                .map(a -> new AndroidInventarioStockResponse.Almacen(a.getId(), a.getCodigo(), a.getNombre()))
                .toList();
        var productos = stockService.consolidatedStock(search).stream().map(row ->
                new AndroidInventarioStockResponse.ProductoStock(
                        row.producto().getId(), row.producto().getCodigo(), row.producto().getNombre(),
                        row.producto().getUnidadMedida().getNombre(), row.total(),
                        almacenes.stream().map(a -> new AndroidInventarioStockResponse.CantidadAlmacen(
                                a.getId(), row.cantidadEn(a.getId()))).toList())
        ).toList();
        return new AndroidInventarioStockResponse(almacenOptions, productos);
    }

    private ProductoForm toForm(AndroidInventarioProductoRequest request, Long id) {
        ProductoForm form = new ProductoForm();
        form.setId(id);
        form.setCodigo(request.codigo());
        form.setNombre(request.nombre());
        form.setCategoriaId(request.categoriaId());
        form.setUnidadMedidaId(request.unidadMedidaId());
        form.setActivo(request.activo());
        return form;
    }

    private AndroidInventarioProductoResponse productoResponse(Producto p) {
        return new AndroidInventarioProductoResponse(p.getId(), p.getCodigo(), p.getNombre(),
                p.getCategoria() == null ? null : p.getCategoria().getId(),
                p.getCategoria() == null ? null : p.getCategoria().getNombre(),
                p.getUnidadMedida().getId(), p.getUnidadMedida().getNombre(), p.getActivo());
    }
}

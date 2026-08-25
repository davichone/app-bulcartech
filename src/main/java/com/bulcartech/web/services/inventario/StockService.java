package com.bulcartech.web.services.inventario;

import com.bulcartech.web.dto.inventario.StockViewRow;
import com.bulcartech.web.entities.general.Almacen;
import com.bulcartech.web.entities.inventario.Producto;
import com.bulcartech.web.entities.inventario.StockAlmacen;
import com.bulcartech.web.repositories.AlmacenRepository;
import com.bulcartech.web.repositories.ProductoRepository;
import com.bulcartech.web.repositories.StockAlmacenRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StockService {
    private final AlmacenRepository almacenRepository;
    private final ProductoRepository productoRepository;
    private final StockAlmacenRepository stockRepository;

    public StockService(AlmacenRepository almacenRepository, ProductoRepository productoRepository,
                        StockAlmacenRepository stockRepository) {
        this.almacenRepository = almacenRepository;
        this.productoRepository = productoRepository;
        this.stockRepository = stockRepository;
    }

    @Transactional(readOnly = true)
    public List<Almacen> activeWarehouses() {
        return almacenRepository.findAllByActivoTrueOrderByNombreAsc();
    }

    @Transactional(readOnly = true)
    public List<StockViewRow> consolidatedStock(String search) {
        List<Producto> products = productoRepository.search(search == null ? "" : search.trim());
        if (products.isEmpty()) return List.of();

        Map<Long, Map<Long, BigDecimal>> amounts = new HashMap<>();
        List<Long> productIds = products.stream().map(Producto::getId).toList();
        for (StockAlmacen stock : stockRepository.findAllByProductoIdIn(productIds)) {
            amounts.computeIfAbsent(stock.getProducto().getId(), ignored -> new HashMap<>())
                    .put(stock.getAlmacen().getId(), stock.getCantidad());
        }

        List<StockViewRow> rows = new ArrayList<>();
        for (Producto product : products) {
            Map<Long, BigDecimal> byWarehouse = amounts.getOrDefault(product.getId(), Map.of());
            BigDecimal total = byWarehouse.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
            rows.add(new StockViewRow(product, byWarehouse, total));
        }
        return rows;
    }
}

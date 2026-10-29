package com.bulcartech.web.services.inventario;

import com.bulcartech.web.dto.inventario.StockViewRow;
import com.bulcartech.web.entities.general.Almacen;
import com.bulcartech.web.entities.inventario.Producto;
import com.bulcartech.web.entities.inventario.StockAlmacen;
import com.bulcartech.web.repositories.AlmacenRepository;
import com.bulcartech.web.repositories.ProductoRepository;
import com.bulcartech.web.repositories.StockAlmacenRepository;
import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class StockService implements StockQuery {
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
        List<Producto> products = productoRepository.search(StringUtils.trimToEmpty(search));
        if (products.isEmpty()) return List.of();

        Table<Long, Long, BigDecimal> amounts = HashBasedTable.create();
        List<Long> productIds = products.stream().map(Producto::getId).toList();
        for (StockAlmacen stock : stockRepository.findAllByProductoIdIn(productIds)) {
            amounts.put(stock.getProducto().getId(), stock.getAlmacen().getId(), stock.getCantidad());
        }

        List<StockViewRow> rows = new ArrayList<>();
        for (Producto product : products) {
            Map<Long, BigDecimal> byWarehouse = Map.copyOf(amounts.row(product.getId()));
            BigDecimal total = byWarehouse.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
            rows.add(new StockViewRow(product, byWarehouse, total));
        }
        return rows;
    }
}

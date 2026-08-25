package com.bulcartech.web.services.inventario;

import com.bulcartech.web.dto.inventario.StockMovementCommand;
import com.bulcartech.web.entities.general.Almacen;
import com.bulcartech.web.entities.inventario.KardexInventario;
import com.bulcartech.web.entities.inventario.Producto;
import com.bulcartech.web.entities.inventario.StockAlmacen;
import com.bulcartech.web.entities.inventario.TipoMovimientoInventario;
import com.bulcartech.web.repositories.*;
import com.bulcartech.web.security.CurrentUserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Locale;

@Service
public class StockMovementService {
    private final AlmacenRepository almacenRepository;
    private final ProductoRepository productoRepository;
    private final StockAlmacenRepository stockRepository;
    private final TipoMovimientoInventarioRepository movementTypeRepository;
    private final KardexInventarioRepository kardexRepository;
    private final CurrentUserService currentUserService;

    public StockMovementService(AlmacenRepository almacenRepository, ProductoRepository productoRepository,
                                StockAlmacenRepository stockRepository,
                                TipoMovimientoInventarioRepository movementTypeRepository,
                                KardexInventarioRepository kardexRepository,
                                CurrentUserService currentUserService) {
        this.almacenRepository = almacenRepository;
        this.productoRepository = productoRepository;
        this.stockRepository = stockRepository;
        this.movementTypeRepository = movementTypeRepository;
        this.kardexRepository = kardexRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional
    public KardexInventario register(StockMovementCommand command) {
        validate(command);
        Producto product = productoRepository.findByIdForUpdate(command.productoId())
                .orElseThrow(() -> new InventoryBusinessException("El producto no existe"));
        Almacen warehouse = almacenRepository.findById(command.almacenId())
                .orElseThrow(() -> new InventoryBusinessException("El almacén no existe"));
        if (!Boolean.TRUE.equals(product.getActivo())) throw new InventoryBusinessException("El producto está inactivo");
        if (!Boolean.TRUE.equals(warehouse.getActivo())) throw new InventoryBusinessException("El almacén está inactivo");

        TipoMovimientoInventario movementType = movementTypeRepository
                .findByCodigoIgnoreCase(command.tipoMovimientoCodigo().trim())
                .orElseThrow(() -> new InventoryBusinessException("El tipo de movimiento no está configurado"));
        String nature = movementType.getNaturaleza().toLowerCase(Locale.ROOT);
        if (!nature.equals("entrada") && !nature.equals("salida")) {
            throw new InventoryBusinessException("La naturaleza del movimiento no es válida");
        }

        StockAlmacen stock = stockRepository.findByAlmacenIdAndProductoId(warehouse.getId(), product.getId())
                .orElseGet(() -> newStock(warehouse, product));
        BigDecimal current = stock.getCantidad() == null ? BigDecimal.ZERO : stock.getCantidad();
        BigDecimal resulting = nature.equals("entrada")
                ? current.add(command.cantidad())
                : current.subtract(command.cantidad());
        if (resulting.signum() < 0) throw new InventoryBusinessException("Stock insuficiente para realizar la salida");

        stock.setCantidad(resulting);
        stockRepository.save(stock);

        KardexInventario kardex = new KardexInventario();
        kardex.setAlmacen(warehouse);
        kardex.setProducto(product);
        kardex.setTipoMovimiento(movementType);
        kardex.setFecha(LocalDateTime.now());
        kardex.setCantidad(command.cantidad());
        kardex.setSaldoCantidad(resulting);
        kardex.setDocumentoReferencia(clean(command.documentoReferencia(), 50));
        kardex.setOrigenTabla(clean(command.origenTabla(), 50));
        kardex.setOrigenId(command.origenId());
        kardex.setUsuario(currentUserService.requireCurrentUser());
        kardex.setObservaciones(clean(command.observaciones(), null));
        return kardexRepository.save(kardex);
    }

    private StockAlmacen newStock(Almacen warehouse, Producto product) {
        StockAlmacen stock = new StockAlmacen();
        stock.setAlmacen(warehouse);
        stock.setProducto(product);
        stock.setCantidad(BigDecimal.ZERO);
        return stock;
    }

    private void validate(StockMovementCommand command) {
        if (command == null || command.almacenId() == null || command.productoId() == null)
            throw new InventoryBusinessException("Producto y almacén son obligatorios");
        if (command.tipoMovimientoCodigo() == null || command.tipoMovimientoCodigo().isBlank())
            throw new InventoryBusinessException("El tipo de movimiento es obligatorio");
        if (command.cantidad() == null || command.cantidad().signum() <= 0)
            throw new InventoryBusinessException("La cantidad debe ser mayor que cero");
        if (command.origenTabla() == null || command.origenTabla().isBlank() || command.origenId() == null)
            throw new InventoryBusinessException("El origen del movimiento es obligatorio");
    }

    private String clean(String value, Integer maxLength) {
        if (value == null || value.isBlank()) return null;
        String cleaned = value.trim();
        return maxLength == null || cleaned.length() <= maxLength ? cleaned : cleaned.substring(0, maxLength);
    }
}

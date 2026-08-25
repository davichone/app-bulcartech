package com.bulcartech.web.services.inventario;

import com.bulcartech.web.dto.inventario.*;
import com.bulcartech.web.entities.general.Almacen;
import com.bulcartech.web.entities.inventario.Producto;
import com.bulcartech.web.entities.inventario.TransferenciaAlmacen;
import com.bulcartech.web.entities.inventario.TransferenciaDetalle;
import com.bulcartech.web.repositories.*;
import com.bulcartech.web.security.CurrentUserService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class TransferenciaService {
    public static final String TRANSFER_OUT = "TRANSFERENCIA_SALIDA";
    public static final String TRANSFER_IN = "TRANSFERENCIA_ENTRADA";

    private final TransferenciaAlmacenRepository transferRepository;
    private final TransferenciaDetalleRepository detailRepository;
    private final AlmacenRepository warehouseRepository;
    private final ProductoRepository productRepository;
    private final StockMovementService stockMovementService;
    private final CurrentUserService currentUserService;

    public TransferenciaService(TransferenciaAlmacenRepository transferRepository,
                                TransferenciaDetalleRepository detailRepository,
                                AlmacenRepository warehouseRepository,
                                ProductoRepository productRepository,
                                StockMovementService stockMovementService,
                                CurrentUserService currentUserService) {
        this.transferRepository = transferRepository;
        this.detailRepository = detailRepository;
        this.warehouseRepository = warehouseRepository;
        this.productRepository = productRepository;
        this.stockMovementService = stockMovementService;
        this.currentUserService = currentUserService;
    }

    @Transactional(readOnly = true)
    public TransferPage search(String status, Long warehouseId, int page) {
        var pageable = PageRequest.of(Math.max(page, 0), 20,
                Sort.by(Sort.Order.desc("fecha"), Sort.Order.desc("id")));
        var transfers = transferRepository.search(status == null ? "" : status.trim(), warehouseId, pageable);
        List<Long> ids = transfers.getContent().stream().map(TransferenciaAlmacen::getId).toList();
        Map<Long, List<TransferenciaDetalle>> details = ids.isEmpty() ? Map.of()
                : detailRepository.findAllByTransferenciaIdInOrderByProductoIdAsc(ids).stream()
                .collect(Collectors.groupingBy(d -> d.getTransferencia().getId(), LinkedHashMap::new, Collectors.toList()));
        return new TransferPage(transfers, details);
    }

    @Transactional
    public TransferenciaAlmacen create(TransferForm form) {
        if (Objects.equals(form.getAlmacenOrigenId(), form.getAlmacenDestinoId()))
            throw new InventoryBusinessException("El almacén de origen y destino deben ser diferentes");
        Almacen origin = activeWarehouse(form.getAlmacenOrigenId());
        Almacen destination = activeWarehouse(form.getAlmacenDestinoId());
        validateItems(form);

        TransferenciaAlmacen transfer = new TransferenciaAlmacen();
        transfer.setAlmacenOrigen(origin);
        transfer.setAlmacenDestino(destination);
        transfer.setFecha(LocalDate.now());
        transfer.setEstado("pendiente");
        transfer.setUsuario(currentUserService.requireCurrentUser());
        transfer.setObservaciones(clean(form.getObservaciones()));
        transfer = transferRepository.save(transfer);

        List<TransferenciaDetalle> details = new ArrayList<>();
        for (TransferItemForm item : form.getDetalles()) {
            Producto product = productRepository.findById(item.getProductoId())
                    .orElseThrow(() -> new InventoryBusinessException("Uno de los productos no existe"));
            if (!Boolean.TRUE.equals(product.getActivo()))
                throw new InventoryBusinessException("El producto " + product.getNombre() + " está inactivo");
            TransferenciaDetalle detail = new TransferenciaDetalle();
            detail.setTransferencia(transfer);
            detail.setProducto(product);
            detail.setCantidad(item.getCantidad());
            details.add(detail);
        }
        detailRepository.saveAll(details);
        return transfer;
    }

    @Transactional
    public void complete(Long id) {
        TransferenciaAlmacen transfer = locked(id);
        requirePending(transfer, "completar");
        List<TransferenciaDetalle> details = detailRepository
                .findAllByTransferenciaIdOrderByProductoIdAsc(transfer.getId());
        if (details.isEmpty()) throw new InventoryBusinessException("La transferencia no tiene productos");

        String reference = "TRF-%06d".formatted(transfer.getId());
        for (TransferenciaDetalle detail : details) {
            stockMovementService.register(new StockMovementCommand(
                    transfer.getAlmacenOrigen().getId(), detail.getProducto().getId(), TRANSFER_OUT,
                    detail.getCantidad(), reference, "inventario.transferencias_almacen",
                    transfer.getId(), transfer.getObservaciones()));
            stockMovementService.register(new StockMovementCommand(
                    transfer.getAlmacenDestino().getId(), detail.getProducto().getId(), TRANSFER_IN,
                    detail.getCantidad(), reference, "inventario.transferencias_almacen",
                    transfer.getId(), transfer.getObservaciones()));
        }
        transfer.setEstado("completada");
        transferRepository.save(transfer);
    }

    @Transactional
    public void cancel(Long id) {
        TransferenciaAlmacen transfer = locked(id);
        requirePending(transfer, "anular");
        transfer.setEstado("anulada");
        transferRepository.save(transfer);
    }

    private void validateItems(TransferForm form) {
        if (form.getDetalles() == null || form.getDetalles().isEmpty())
            throw new InventoryBusinessException("Agregue al menos un producto");
        Set<Long> products = new HashSet<>();
        for (TransferItemForm item : form.getDetalles()) {
            if (item.getProductoId() == null || item.getCantidad() == null || item.getCantidad().signum() <= 0)
                throw new InventoryBusinessException("Todos los productos deben tener una cantidad mayor que cero");
            if (!products.add(item.getProductoId()))
                throw new InventoryBusinessException("No repita un producto dentro de la transferencia");
        }
    }

    private Almacen activeWarehouse(Long id) {
        Almacen warehouse = warehouseRepository.findById(id)
                .orElseThrow(() -> new InventoryBusinessException("El almacén no existe"));
        if (!Boolean.TRUE.equals(warehouse.getActivo()))
            throw new InventoryBusinessException("El almacén " + warehouse.getNombre() + " está inactivo");
        return warehouse;
    }

    private TransferenciaAlmacen locked(Long id) {
        return transferRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new InventoryBusinessException("La transferencia no existe"));
    }

    private void requirePending(TransferenciaAlmacen transfer, String action) {
        if (!"pendiente".equals(transfer.getEstado()))
            throw new InventoryBusinessException("Solo se puede " + action + " una transferencia pendiente");
    }

    private String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}

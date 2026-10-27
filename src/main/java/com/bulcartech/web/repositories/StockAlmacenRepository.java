package com.bulcartech.web.repositories;

import com.bulcartech.web.entities.inventario.StockAlmacen;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface StockAlmacenRepository extends JpaRepository<StockAlmacen, Long> {

    @EntityGraph(attributePaths = {"almacen", "producto"})
    List<StockAlmacen> findAllByProductoIdIn(Collection<Long> productIds);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<StockAlmacen> findByAlmacenIdAndProductoId(Long almacenId, Long productoId);

    Optional<StockAlmacen> findOneByAlmacenIdAndProductoId(Long almacenId, Long productoId);
}

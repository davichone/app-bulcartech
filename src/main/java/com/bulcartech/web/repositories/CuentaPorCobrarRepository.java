package com.bulcartech.web.repositories;

import com.bulcartech.web.entities.finanzas.CuentaPorCobrar;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;

public interface CuentaPorCobrarRepository extends JpaRepository<CuentaPorCobrar, Long> {

    boolean existsByVentaId(Long ventaId);

    @EntityGraph(attributePaths = {
            "venta", "venta.cliente", "venta.cliente.persona", "venta.almacen"
    })
    Page<CuentaPorCobrar> findAll(Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select c from CuentaPorCobrar c
            join fetch c.venta v
            join fetch v.almacen
            join fetch v.cliente cliente
            join fetch cliente.persona
            where c.id = :id
            """)
    Optional<CuentaPorCobrar> findByIdForUpdate(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from CuentaPorCobrar c where c.venta.id = :ventaId")
    Optional<CuentaPorCobrar> findByVentaIdForUpdate(@Param("ventaId") Long ventaId);

    @Modifying
    @Query("""
            update CuentaPorCobrar c set c.estado = 'vencido', c.updatedAt = CURRENT_TIMESTAMP
            where c.estado in ('pendiente', 'parcial')
              and c.fechaVencimiento is not null
              and c.fechaVencimiento < :hoy
            """)
    int markExpired(@Param("hoy") LocalDate hoy);
}

package com.bulcartech.web.repositories;

import com.bulcartech.web.entities.finanzas.CuentaPorPagar;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CuentaPorPagarRepository extends JpaRepository<CuentaPorPagar, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from CuentaPorPagar c where c.compra.id=:compraId")
    Optional<CuentaPorPagar> findByCompraIdForUpdate(@Param("compraId") Long compraId);

    @EntityGraph(attributePaths = {"compra", "compra.almacenDestino", "gasto", "gasto.almacen", "proveedor", "proveedor.persona"})
    Page<CuentaPorPagar> findAll(Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select c from CuentaPorPagar c
            left join fetch c.compra compra
            left join fetch compra.almacenDestino
            left join fetch c.gasto gasto
            left join fetch gasto.almacen
            join fetch c.proveedor proveedor
            join fetch proveedor.persona
            where c.id = :id
            """)
    Optional<CuentaPorPagar> findByIdForUpdate(@Param("id") Long id);
}
